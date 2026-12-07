package com.themountain.api.service;

import com.themountain.api.dto.claim.AdminReturnResponse;
import com.themountain.api.entity.FactPayment;
import com.themountain.api.entity.FactRefund;
import com.themountain.api.entity.FactReturn;
import com.themountain.api.entity.FactSalesOrder;
import com.themountain.api.entity.FactSalesOrderItem;
import com.themountain.api.entity.FactStockIn;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.FactPaymentRepository;
import com.themountain.api.repository.FactRefundRepository;
import com.themountain.api.repository.FactReturnRepository;
import com.themountain.api.repository.FactSalesOrderItemRepository;
import com.themountain.api.repository.FactSalesOrderRepository;
import com.themountain.api.repository.FactStockInRepository;
import com.themountain.api.service.support.ResponseNames;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import com.themountain.api.service.support.OrderStatus;
import com.themountain.api.service.support.RefundStatus;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReturnService {

    private final FactReturnRepository returnRepository;
    private final FactSalesOrderItemRepository orderItemRepository;
    private final FactSalesOrderRepository orderRepository;
    private final FactPaymentRepository paymentRepository;
    private final FactRefundRepository refundRepository;
    private final FactStockInRepository stockInRepository;
    private final InventoryService inventoryService;
    private final OrderStatusHistoryService orderStatusHistoryService;
    private final SalesRecordingService salesRecordingService;
    private final PointService pointService;

    public Page<AdminReturnResponse> listReturns(Pageable pageable) {
        Page<FactReturn> page = returnRepository.findAll(pageable);
        return new PageImpl<>(ResponseNames.fillList(toResponses(page.getContent())), pageable, page.getTotalElements());
    }

    /** 반품 행에 주문상품·주문 정보를 한 번에 읽어 붙인다(행마다 조회하지 않는다). */
    private List<AdminReturnResponse> toResponses(List<FactReturn> returns) {
        Map<Long, FactSalesOrderItem> itemsBySeq = orderItemRepository.findAllById(
                        returns.stream().map(FactReturn::getOrderItemSeq).filter(Objects::nonNull).distinct().toList())
                .stream().collect(Collectors.toMap(FactSalesOrderItem::getOrderItemSeq, Function.identity()));
        Map<String, FactSalesOrder> ordersById = orderRepository.findAllById(
                        itemsBySeq.values().stream().map(FactSalesOrderItem::getOrderId).distinct().toList())
                .stream().collect(Collectors.toMap(FactSalesOrder::getOrderId, Function.identity()));
        return returns.stream().map(r -> {
            FactSalesOrderItem item = itemsBySeq.get(r.getOrderItemSeq());
            FactSalesOrder order = item == null ? null : ordersById.get(item.getOrderId());
            BigDecimal lineAmount = item == null ? BigDecimal.ZERO : returnedLineAmount(item, r);
            BigDecimal totalAmount = order == null || order.getTotalAmount() == null ? BigDecimal.ZERO : order.getTotalAmount();
            BigDecimal netAmount = order == null || order.getNetAmount() == null ? BigDecimal.ZERO : order.getNetAmount();
            BigDecimal shippingFee = order == null || order.getShippingFee() == null ? BigDecimal.ZERO : order.getShippingFee();
            return new AdminReturnResponse(
                    r.getReturnId(),
                    item == null ? null : item.getOrderId(),
                    order == null ? null : order.getCustomerId(),
                    item == null ? null : item.getProductId(),
                    item == null ? null : item.getProductName(),
                    item == null ? null : item.getColor(),
                    item == null ? null : item.getSize(),
                    r.getQty(), r.getReason(), r.getClaimReasonCd(), null, r.getStatus(),
                    r.getReturnDate(), r.getCreatedAt(),
                    calculateRefundAmount(lineAmount, totalAmount, netAmount, shippingFee)
            );
        }).toList();
    }
    /** 관리자 검수 처리. 정상 상품만 판매 재고로 복구하고, 반품 금액은 가상 환불 원장에 기록한다. */
    @Transactional
    public AdminReturnResponse completeInspection(Long returnId, String condition) {
        if (!"NORMAL".equals(condition) && !"DEFECT".equals(condition)) {
            throw BusinessRuleException.badRequest("검수 결과는 정상 또는 불량 중 하나를 선택해 주세요.");
        }

        // 반품 행을 먼저 잠가 같은 반품이 동시에 두 번 검수(재고 이중 입고)되지 않게 한다.
        FactReturn ret = returnRepository.findByIdForUpdate(returnId)
                .orElseThrow(() -> BusinessRuleException.notFound("반품 건을 찾을 수 없습니다."));
        if (!OrderStatus.INSPECTION_PENDING.equals(ret.getStatus())) {
            throw BusinessRuleException.badRequest("검수대기 상태의 반품만 처리할 수 있습니다.");
        }

        FactSalesOrderItem item = orderItemRepository.findById(ret.getOrderItemSeq())
                .orElseThrow(() -> BusinessRuleException.notFound("주문 상품을 찾을 수 없습니다."));
        FactSalesOrder order = orderRepository.findByOrderIdForUpdate(item.getOrderId())
                .orElseThrow(() -> BusinessRuleException.notFound("주문을 찾을 수 없습니다."));
        LocalDateTime now = LocalDateTime.now();

        if (!refundRepository.existsByReturnId(returnId)) {
            FactPayment payment = paymentRepository.findByOrderId(order.getOrderId()).stream()
                    .filter(p -> "완료".equals(p.getStatus()))
                    .findFirst()
                    .orElseThrow(() -> BusinessRuleException.badRequest("환불할 수 있는 완료 결제 내역이 없습니다."));
            BigDecimal returnedAmount = returnedLineAmount(item, ret);
            BigDecimal refundAmount = calculateRefundAmount(
                    returnedAmount,
                    order.getTotalAmount(), order.getNetAmount(), order.getShippingFee());
            FactRefund refund = new FactRefund();
            refund.setOrderId(order.getOrderId());
            refund.setPaymentId(payment.getPaymentId());
            refund.setAmount(refundAmount);
            refund.setReason(ret.getReason() == null ? "반품 환불" : ret.getReason());
            refund.setRefundDate(LocalDate.now());
            refund.setReturnId(returnId);
            refund.setStatus(RefundStatus.COMPLETED);
            refundRepository.save(refund);
            // 환불은 실결제액 기준이라 사용 포인트에 해당하는 몫은 돌려받지 못하므로, 반품 품목에 배분된 포인트를 반환한다.
            BigDecimal lineAmountForPoint = returnedAmount;
            if (order.getPointAmount() != null && order.getPointAmount().signum() > 0
                    && order.getTotalAmount() != null && order.getTotalAmount().signum() > 0) {
                int pointShare = order.getPointAmount().multiply(lineAmountForPoint)
                        .divide(order.getTotalAmount(), 0, RoundingMode.DOWN).intValue();
                pointService.refundUsedPointsForReturn(order.getCustomerId(), pointShare, returnId);
            }
            log.info("[Return] 환불 기록 returnId={} orderId={} paymentId={} amount={}",
                    returnId, order.getOrderId(), payment.getPaymentId(), refundAmount);
        }

        if ("NORMAL".equals(condition)) {
            // 정상 반품은 원 출고 창고로 되돌린다.
            String warehouseId = inventoryService.returnWarehouseId(order.getOrderId(), item.getProductId());
            FactStockIn stockIn = new FactStockIn();
            stockIn.setProductId(item.getProductId());
            stockIn.setWarehouseId(warehouseId);
            stockIn.setQty(ret.getQty());
            stockIn.setSourceType("반품입고");
            stockIn.setStockInDate(LocalDate.now());
            stockIn.setReturnId(returnId);
            stockInRepository.save(stockIn);

            inventoryService.recordTxn(item.getProductId(), warehouseId, "입고",
                    ret.getQty(), InventoryService.INV_NORMAL, "반품", String.valueOf(returnId), now);
            inventoryService.syncStatus(item.getProductId());
            ret.setStatus("완료");
            log.info("[Return] 반품 입고 returnId={} productId={} qty={}", returnId, item.getProductId(), ret.getQty());
        } else {
            // 불량 상품은 반품 이력과 환불만 남기고 판매 가능 재고에는 더하지 않는다.
            ret.setStatus("불량");
            log.info("[Return] 불량 판정 returnId={} productId={} qty={}", returnId, item.getProductId(), ret.getQty());
        }
        returnRepository.save(ret);

        // 환불 확정 시점에만 원 판매 실적을 반품 수량 비율만큼 차감한다(접수만으로는 차감 안 함, 반품 행 잠금 → 주문 잠금 후 실행).
        salesRecordingService.recordReturnDeduction(ret);
        if (returnRepository.countActiveByOrderId(order.getOrderId()) == 0) {
            // 주문의 모든 품목이 반품됐을 때만 반품완료. 일부만 반품했으면 나머지 품목이 구매확정·교환을 계속할 수 있게 배송완료로 되돌린다.
            Map<Long, Long> finishedQtyBySeq = new HashMap<>();
            for (Object[] row : returnRepository.sumFinishedQtyByOrderId(order.getOrderId())) {
                finishedQtyBySeq.put((Long) row[0], ((Number) row[1]).longValue());
            }
            boolean allReturned = orderItemRepository.findByOrderId(order.getOrderId()).stream()
                    .allMatch(orderItem -> finishedQtyBySeq.getOrDefault(orderItem.getOrderItemSeq(), 0L) >= orderItem.getQty());
            String nextStatus = allReturned ? OrderStatus.RETURN_COMPLETED : OrderStatus.DELIVERED;
            String previousStatus = order.getStatus();
            order.setStatus(nextStatus);
            orderRepository.save(order);
            orderStatusHistoryService.recordOrderStatusHist(order.getOrderId(), previousStatus, nextStatus,
                    "ADMIN", null, allReturned ? "반품 검수 및 가상 환불 처리 완료" : "일부 품목 반품 처리 완료(나머지 품목은 배송완료 유지)", now);
            log.info("[Return] 주문 상태 변경 orderId={} {} -> {}", order.getOrderId(), previousStatus, nextStatus);
        }

        return ResponseNames.fillOne(toResponses(List.of(ret)).get(0));
    }

    /** 반품 수량만큼의 상품 금액(품목 금액 × 반품 수량 ÷ 주문 수량). 전량 반품이면 품목 금액 그대로이다. */
    private BigDecimal returnedLineAmount(FactSalesOrderItem item, FactReturn ret) {
        BigDecimal amount = item.getAmount() == null ? BigDecimal.ZERO : item.getAmount();
        if (item.getQty() == null || item.getQty() <= 0 || ret.getQty() == null || ret.getQty() >= item.getQty()) return amount;
        return amount.multiply(BigDecimal.valueOf(ret.getQty())).divide(BigDecimal.valueOf(item.getQty()), 2, RoundingMode.HALF_UP);
    }

    /**
     * 상품 금액 비율로 실결제액을 배분한다. 배송비는 상품에 배분하지 않으므로
     * 실결제액에서 배송비를 뺀 금액을 기준으로 계산해 초과 환불을 막는다.
     */
    private BigDecimal calculateRefundAmount(BigDecimal lineAmount, BigDecimal orderTotal,
                                             BigDecimal netAmount, BigDecimal shippingFee) {
        if (orderTotal == null || netAmount == null || orderTotal.signum() <= 0) return lineAmount;
        BigDecimal goodsPaid = netAmount.subtract(shippingFee == null ? BigDecimal.ZERO : shippingFee)
                .max(BigDecimal.ZERO);
        return lineAmount.multiply(goodsPaid).divide(orderTotal, 2, RoundingMode.HALF_UP);
    }
}
