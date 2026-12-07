package com.themountain.api.service;

import com.themountain.api.service.support.ResponseNames;

import com.themountain.api.dto.order.FactDiscountResponse;
import com.themountain.api.dto.order.FactOrderCancelItemResponse;
import com.themountain.api.dto.order.FactOrderCancelResponse;
import com.themountain.api.dto.order.FactPaymentResponse;
import com.themountain.api.dto.order.FactRefundResponse;
import com.themountain.api.dto.order.FactSalesOrderItemResponse;
import com.themountain.api.dto.order.FactSalesOrderResponse;
import com.themountain.api.dto.order.UpdateOrderShippingRequest;
import com.themountain.api.entity.FactSalesOrder;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.FactDiscountRepository;
import com.themountain.api.repository.FactOrderCancelItemRepository;
import com.themountain.api.repository.FactOrderCancelRepository;
import com.themountain.api.repository.FactPaymentRepository;
import com.themountain.api.repository.FactRefundRepository;
import com.themountain.api.repository.FactSalesOrderItemRepository;
import com.themountain.api.repository.FactSalesOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import com.themountain.api.service.support.OrderStatus;

/**
 * 주문/결제/취소 데이터의 관리자 조회 API 매핑을 담당한다. 실제 주문 생성·할인·재고예약 흐름은 OrderService에 유지한다.
 * 결제·환불·할인·취소·취소 품목은 주문·취소 흐름에서 자동 생성되므로 수동 등록·삭제는 없다(CODING_GUIDE 2-9-1).
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderTransactionDataService {
    private final FactSalesOrderRepository orderRepository;
    private final FactSalesOrderItemRepository orderItemRepository;
    private final FactPaymentRepository paymentRepository;
    private final FactRefundRepository refundRepository;
    private final FactDiscountRepository discountRepository;
    private final FactOrderCancelRepository cancelRepository;
    private final FactOrderCancelItemRepository cancelItemRepository;

    public Page<FactSalesOrderResponse> listOrders(Pageable pageable) {
        return ResponseNames.fillPage(orderRepository.findAll(pageable).map(FactSalesOrderResponse::from));
    }
    public Optional<FactSalesOrderResponse> getOrder(String id) {
        return ResponseNames.fillOptional(orderRepository.findById(id).map(FactSalesOrderResponse::from));
    }
    /** 결제완료·배송시작 전 주문의 배송/연락 필드만 변경한다. 주문 계산값과 상태는 보존한다. */
    @Transactional
    public Optional<FactSalesOrderResponse> updateShippingInfo(String id, UpdateOrderShippingRequest request) {
        FactSalesOrder order = orderRepository.findByOrderIdForUpdate(id).orElse(null);
        if (order == null) return Optional.empty();
        if (!OrderStatus.PAID.equals(order.getStatus())) {
            throw BusinessRuleException.conflict(
                    "배송이 시작되었거나 취소된 주문은 배송 정보를 수정할 수 없습니다.");
        }
        order.setShippingName(request.getShippingName());
        order.setShippingPhone(request.getShippingPhone());
        order.setShippingAddress(request.getShippingAddress());
        order.setGuestEmail(request.getGuestEmail());
        order.setUpdatedAt(LocalDateTime.now());
        return ResponseNames.fillOptional(Optional.of(FactSalesOrderResponse.from(orderRepository.save(order))));
    }

    public Page<FactSalesOrderItemResponse> listOrderItems(Pageable pageable) {
        return orderItemRepository.findAll(pageable).map(FactSalesOrderItemResponse::from);
    }
    public Optional<FactSalesOrderItemResponse> getOrderItem(Long id) {
        return orderItemRepository.findById(id).map(FactSalesOrderItemResponse::from);
    }

    public Page<FactPaymentResponse> listPayments(Pageable pageable) {
        Page<com.themountain.api.entity.FactPayment> page = paymentRepository.findAll(pageable);
        // 페이지의 환불 합계를 쿼리 1번으로 구한다.
        java.util.List<Long> paymentIds = page.getContent().stream()
                .map(com.themountain.api.entity.FactPayment::getPaymentId).toList();
        java.util.Map<Long, java.math.BigDecimal> refundedByPayment = new java.util.HashMap<>();
        if (!paymentIds.isEmpty()) {
            for (Object[] row : refundRepository.sumCompletedAmountByPaymentIds(paymentIds)) {
                refundedByPayment.put(((Number) row[0]).longValue(), (java.math.BigDecimal) row[1]);
            }
        }
        return page.map(p -> paymentResponse(p,
                refundedByPayment.getOrDefault(p.getPaymentId(), java.math.BigDecimal.ZERO)));
    }
    public Optional<FactPaymentResponse> getPayment(Long id) {
        return paymentRepository.findById(id)
                .map(p -> paymentResponse(p, refundRepository.sumCompletedAmountByPaymentId(p.getPaymentId())));
    }

    private FactPaymentResponse paymentResponse(com.themountain.api.entity.FactPayment payment,
                                                java.math.BigDecimal refunded) {
        FactPaymentResponse response = FactPaymentResponse.from(payment);
        java.math.BigDecimal amount = payment.getAmount() != null ? payment.getAmount() : java.math.BigDecimal.ZERO;
        response.setRefundedAmount(refunded);
        response.setNetPaidAmount(amount.subtract(refunded).max(java.math.BigDecimal.ZERO));
        return response;
    }

    public Page<FactRefundResponse> listRefunds(Pageable pageable) {
        return refundRepository.findAll(pageable).map(FactRefundResponse::from);
    }
    public Optional<FactRefundResponse> getRefund(Long id) {
        return refundRepository.findById(id).map(FactRefundResponse::from);
    }

    public Page<FactDiscountResponse> listDiscounts(Pageable pageable) {
        return ResponseNames.fillPage(discountRepository.findAll(pageable).map(FactDiscountResponse::from));
    }
    public Optional<FactDiscountResponse> getDiscount(Long id) {
        return ResponseNames.fillOptional(discountRepository.findById(id).map(FactDiscountResponse::from));
    }

    public Page<FactOrderCancelResponse> listCancels(Pageable pageable) {
        return ResponseNames.fillPage(cancelRepository.findAll(pageable).map(FactOrderCancelResponse::from));
    }
    public Optional<FactOrderCancelResponse> getCancel(Long id) {
        return ResponseNames.fillOptional(cancelRepository.findById(id).map(FactOrderCancelResponse::from));
    }

    public Page<FactOrderCancelItemResponse> listCancelItems(Pageable pageable) {
        return ResponseNames.fillPage(cancelItemRepository.findAll(pageable).map(FactOrderCancelItemResponse::from));
    }
    public Optional<FactOrderCancelItemResponse> getCancelItem(Long id) {
        return ResponseNames.fillOptional(cancelItemRepository.findById(id).map(FactOrderCancelItemResponse::from));
    }
}
