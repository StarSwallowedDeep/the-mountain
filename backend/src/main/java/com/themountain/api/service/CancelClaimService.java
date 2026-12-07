package com.themountain.api.service;

import com.themountain.api.dto.claim.ClaimRequest;
import com.themountain.api.dto.claim.ClaimResponse;
import com.themountain.api.entity.FactCouponUsage;
import com.themountain.api.entity.FactOrderCancel;
import com.themountain.api.entity.FactOrderCancelItem;
import com.themountain.api.entity.FactPayment;
import com.themountain.api.entity.FactRefund;
import com.themountain.api.entity.FactSalesOrder;
import com.themountain.api.entity.FactSalesOrderItem;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.DimCouponRepository;
import com.themountain.api.repository.FactCouponUsageRepository;
import com.themountain.api.repository.FactCustomerCouponRepository;
import com.themountain.api.repository.FactInventoryTransactionRepository;
import com.themountain.api.repository.FactOrderCancelItemRepository;
import com.themountain.api.repository.FactOrderCancelRepository;
import com.themountain.api.repository.FactPaymentRepository;
import com.themountain.api.repository.FactRefundRepository;
import com.themountain.api.repository.FactSalesOrderItemRepository;
import com.themountain.api.repository.FactSalesOrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import com.themountain.api.service.support.OrderStatus;
import com.themountain.api.service.support.RefundStatus;

/**
 * 주문 취소 업무 흐름을 담당한다.
 * 취소에 포함되는 결제·쿠폰·포인트·재고 처리는 하나의 기존 트랜잭션에서 실행한다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CancelClaimService {

    private final FactSalesOrderRepository orderRepository;
    private final FactSalesOrderItemRepository orderItemRepository;
    private final FactOrderCancelRepository cancelRepository;
    private final FactOrderCancelItemRepository cancelItemRepository;
    private final FactPaymentRepository paymentRepository;
    private final FactRefundRepository refundRepository;
    private final FactCouponUsageRepository couponUsageRepository;
    private final FactCustomerCouponRepository customerCouponRepository;
    private final DimCouponRepository couponRepository;
    private final FactInventoryTransactionRepository inventoryTransactionRepository;
    private final OrderStatusHistoryService orderStatusHistoryService;
    private final PointService pointService;
    private final InventoryService inventoryService;
    private final OrderService orderService;

    @Transactional(propagation = Propagation.MANDATORY)
    public ClaimResponse processCancel(FactSalesOrder order, ClaimRequest req) {
        FactOrderCancel existing = cancelRepository.findByOrderId(order.getOrderId()).orElse(null);
        if (existing != null) {
            throw BusinessRuleException.badRequest("이미 취소 신청된 주문입니다.");
        }

        LocalDateTime now = LocalDateTime.now();
        String previousStatus = order.getStatus();
        BigDecimal cancelAmount = order.getNetAmount() != null ? order.getNetAmount() : BigDecimal.ZERO;

        FactOrderCancel cancel = createCancelRecord(order, req, cancelAmount, now);

        List<FactSalesOrderItem> items = orderItemRepository.findByOrderId(order.getOrderId());
        saveCancelItems(cancel, items, now);

        // 배송 전 취소는 예약만 해제한다. 실물 출고 원장은 건드리지 않는다.
        inventoryService.releaseReservations(order.getOrderId(), now);

        FactPayment payment = cancelCompletedPayment(order, now);
        createRefund(cancel, order, req, payment, cancelAmount, now);
        restoreCouponUsages(order, now);
        restoreUsedPoints(order);
        restoreInventory(order, items, now);
        completeOrderCancellation(order, previousStatus, now);
        completeCancelRecord(cancel, now);

        orderService.recalculateCustomerGrade(order.getCustomerId());
        log.info("[Cancel] 주문 취소 cancelId={} orderId={} refund={} point={} coupon={}",
                cancel.getCancelId(), order.getOrderId(), cancelAmount, order.getPointAmount(), order.getCouponAmount());

        return ClaimResponse.builder()
                .claimId(cancel.getCancelId())
                .claimType("취소")
                .status("COMPLETED")
                .message("주문 취소 및 환불이 완료되었습니다.")
                .build();
    }

    private FactOrderCancel createCancelRecord(
            FactSalesOrder order,
            ClaimRequest req,
            BigDecimal cancelAmount,
            LocalDateTime now
    ) {
        FactOrderCancel cancel = new FactOrderCancel();
        cancel.setOrderId(order.getOrderId());
        cancel.setCancelType("주문취소");
        cancel.setClaimReasonCd(req.getClaimReasonCd() != null ? req.getClaimReasonCd() : "CUSTOMER");
        cancel.setReasonDetail(req.getReason());
        cancel.setRequestedByType("CUSTOMER");
        cancel.setRequestedById(order.getCustomerId());
        cancel.setRequestedAt(now);
        cancel.setStatus("REQUESTED");
        cancel.setCancelAmount(cancelAmount);
        return cancelRepository.saveAndFlush(cancel);
    }

    private void saveCancelItems(
            FactOrderCancel cancel,
            List<FactSalesOrderItem> items,
            LocalDateTime now
    ) {
        for (FactSalesOrderItem item : items) {
            FactOrderCancelItem cancelItem = new FactOrderCancelItem();
            cancelItem.setCancelId(cancel.getCancelId());
            cancelItem.setOrderItemSeq(item.getOrderItemSeq());
            cancelItem.setCancelQty(item.getQty());
            cancelItem.setCancelAmount(item.getAmount() != null ? item.getAmount() : BigDecimal.ZERO);
            cancelItemRepository.save(cancelItem);
        }
    }

    private FactPayment cancelCompletedPayment(FactSalesOrder order, LocalDateTime now) {
        // 가상 결제: 결제 완료 건을 취소 처리하고 환불 원장을 즉시 생성한다.
        List<FactPayment> payments = paymentRepository.findByOrderId(order.getOrderId());
        FactPayment payment = payments.stream()
                .filter(p -> "완료".equals(p.getStatus()))
                .findFirst()
                .orElseThrow(() -> BusinessRuleException.badRequest("취소할 수 있는 완료 결제 내역이 없습니다."));
        payment.setStatus("취소");
        paymentRepository.save(payment);
        return payment;
    }

    private void createRefund(
            FactOrderCancel cancel,
            FactSalesOrder order,
            ClaimRequest req,
            FactPayment payment,
            BigDecimal cancelAmount,
            LocalDateTime now
    ) {
        if (refundRepository.existsByCancelId(cancel.getCancelId())) {
            throw BusinessRuleException.badRequest("이미 환불 처리된 취소 건입니다.");
        }
        FactRefund refund = new FactRefund();
        refund.setOrderId(order.getOrderId());
        refund.setPaymentId(payment.getPaymentId());
        refund.setAmount(cancelAmount);
        refund.setReason(req.getReason() != null ? req.getReason() : "주문 취소");
        refund.setRefundDate(LocalDate.now());
        refund.setCancelId(cancel.getCancelId());
        refund.setStatus(RefundStatus.COMPLETED);
        refundRepository.save(refund);
        log.info("[Cancel] 환불 기록 cancelId={} orderId={} paymentId={} amount={}",
                cancel.getCancelId(), order.getOrderId(), payment.getPaymentId(), cancelAmount);
    }

    private void restoreCouponUsages(FactSalesOrder order, LocalDateTime now) {
        // 주문에 연결된 쿠폰 사용 기록을 찾아 보유 쿠폰과 사용 횟수를 복원한다.
        for (FactCouponUsage usage : couponUsageRepository.findByOrderId(order.getOrderId())) {
            customerCouponRepository.findByCustomerIdAndCouponId(usage.getCustomerId(), usage.getCouponId())
                    .ifPresent(customerCoupon -> {
                        customerCoupon.setUsed("N");
                        customerCouponRepository.save(customerCoupon);
                    });
            couponRepository.findById(usage.getCouponId()).ifPresent(coupon -> {
                coupon.setUsedCount(Math.max(0, coupon.getUsedCount() - 1));
                couponRepository.save(coupon);
            });
            // 취소된 주문의 쿠폰 사용 이력은 남기지 않는다(다시 쓰면 새 이력이 생긴다).
            couponUsageRepository.delete(usage);
            log.info("[Cancel] 쿠폰 복원 orderId={} couponId={}", order.getOrderId(), usage.getCouponId());
        }
    }

    private void restoreUsedPoints(FactSalesOrder order) {
        // 사용 포인트 반환. 비회원은 포인트를 사용하지 않으므로 PointService에서 제외한다.
        if (order.getPointAmount() != null && order.getPointAmount().compareTo(BigDecimal.ZERO) > 0) {
            pointService.refundUsedPoints(order.getCustomerId(), order.getPointAmount().intValue(), order.getOrderId());
        }
    }

    private void restoreInventory(
            FactSalesOrder order,
            List<FactSalesOrderItem> items,
            LocalDateTime now
    ) {
        // 주문 생성 시 차감한 재고를 원장에 반대 거래로 기록한다. 취소 상태에서 재고를 복원한다.
        if (inventoryTransactionRepository.existsByRefTypeAndRefIdAndTxnType("주문", order.getOrderId(), "출고")) {
            for (FactSalesOrderItem item : items) {
                // 이미 출고된 주문이므로 출고했던 창고로 되돌린다.
                String warehouseId = inventoryService.returnWarehouseId(order.getOrderId(), item.getProductId());
                inventoryService.recordTxn(item.getProductId(), warehouseId, "입고",
                        item.getQty(), InventoryService.INV_NORMAL, "주문취소", order.getOrderId(), now);
                log.info("[Cancel] 재고 복원 orderId={} productId={} qty={}", order.getOrderId(), item.getProductId(), item.getQty());
            }
            items.stream().map(FactSalesOrderItem::getProductId).distinct().forEach(inventoryService::syncStatus);
        }
    }

    private void completeOrderCancellation(
            FactSalesOrder order,
            String previousStatus,
            LocalDateTime now
    ) {
        order.setStatus(OrderStatus.CANCELED);
        orderRepository.save(order);
        orderStatusHistoryService.recordOrderStatusHist(order.getOrderId(), previousStatus, OrderStatus.CANCELED,
                "CUSTOMER", order.getCustomerId(), "주문 취소 및 가상 환불 완료", now);
    }

    private void completeCancelRecord(FactOrderCancel cancel, LocalDateTime now) {
        cancel.setStatus("COMPLETED");
        cancel.setCancelledAt(now);
        cancelRepository.save(cancel);
    }
}
