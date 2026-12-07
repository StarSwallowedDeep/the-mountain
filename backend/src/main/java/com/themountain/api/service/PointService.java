package com.themountain.api.service;

import com.themountain.api.entity.FactCustomerPoint;
import com.themountain.api.entity.FactSalesOrder;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.DimCustomerRepository;
import com.themountain.api.repository.FactCustomerPointRepository;
import com.themountain.api.repository.FactRefundRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PointService {

    private final FactCustomerPointRepository pointRepository;
    private final DimCustomerRepository customerRepository;
    private final FactRefundRepository refundRepository;

    // 등급별 적립률
    private static final BigDecimal BRONZE_RATE = new BigDecimal("0.01");
    private static final BigDecimal SILVER_RATE = new BigDecimal("0.02");
    private static final BigDecimal GOLD_RATE   = new BigDecimal("0.03");
    private static final BigDecimal VIP_RATE    = new BigDecimal("0.05");

    public int getBalance(String customerId) {
        return pointRepository.sumPointByCustomerId(customerId);
    }

    /**
     * 구매확정된 주문의 포인트를 적립한다(수동·자동 구매확정 공용). 비회원은 제외한다.
     * 적립 기준은 실결제액에서 배송비와 이미 환불된 금액을 뺀 상품 결제액이고, 같은 주문은 한 번만 적립한다.
     */
    @Transactional
    public int earnForConfirmedOrder(FactSalesOrder order) {
        String customerId = order.getCustomerId();
        if (customerId == null || customerId.isBlank() || "GUEST".equals(customerId)) return 0;
        String tag = orderTag(order.getOrderId());
        if (pointRepository.existsByCustomerIdAndReasonContaining(customerId, tag)) return 0;
        BigDecimal net = order.getNetAmount() != null ? order.getNetAmount() : BigDecimal.ZERO;
        BigDecimal shipping = order.getShippingFee() != null ? order.getShippingFee() : BigDecimal.ZERO;
        BigDecimal base = net.subtract(shipping).subtract(refundRepository.sumCompletedAmountByOrderId(order.getOrderId()));
        if (base.signum() <= 0) return 0;
        return customerRepository.findById(customerId)
                .map(customer -> earn(customerId, customer.getGrade(), base, order.getOrderId()))
                .orElse(0);
    }

    private static String orderTag(String orderId) {
        return "[" + orderId + "]";
    }

    private int earn(String customerId, String grade, BigDecimal netAmount, String orderId) {
        BigDecimal rate = switch (grade == null ? "BRONZE" : grade.toUpperCase()) {
            case "SILVER" -> SILVER_RATE;
            case "GOLD"   -> GOLD_RATE;
            case "VIP"    -> VIP_RATE;
            default       -> BRONZE_RATE;
        };
        int points = netAmount.multiply(rate).setScale(0, RoundingMode.FLOOR).intValue();
        if (points <= 0) return 0;

        int ratePercent = rate.movePointRight(2).intValue();
        record(customerId, points, "구매확정 적립 (" + ratePercent + "%)" + (orderId == null ? "" : " " + orderTag(orderId)), "MILEAGE");
        log.info("[Point] 적립 customerId={} points={} rate={}%", customerId, points, ratePercent);
        return points;
    }

    /**
     * 포인트를 사용한다. 같은 고객의 동시 사용으로 잔액 검사가 겹치지 않도록
     * 고객 행을 잠근 뒤 잔액을 확인한다.
     */
    @Transactional
    public void use(String customerId, int amount) {
        if (amount <= 0) {
            throw BusinessRuleException.badRequest("사용 포인트는 0보다 커야 합니다.");
        }
        customerRepository.findByCustomerIdForUpdate(customerId)
                .orElseThrow(() -> BusinessRuleException.notFound("고객 정보를 찾을 수 없습니다."));
        int balance = getBalance(customerId);
        if (amount > balance) {
            log.warn("[Point] 잔액 부족 customerId={} request={} balance={}", customerId, amount, balance);
            throw BusinessRuleException.badRequest("포인트 잔액이 부족합니다. 보유: " + balance + "P");
        }
        record(customerId, -amount, "포인트 사용", "MILEAGE");
        log.info("[Point] 사용 customerId={} points={} balanceBefore={}", customerId, amount, balance);
    }

    /** 취소된 주문에서 사용한 포인트를 원장에 반환한다. */
    @Transactional
    public void refundUsedPoints(String customerId, int amount, String orderId) {
        if (customerId == null || customerId.isBlank() || "GUEST".equals(customerId) || amount <= 0) return;
        record(customerId, amount, "주문 취소 포인트 반환 (" + orderId + ")", "MILEAGE");
        log.info("[Point] 반환 customerId={} orderId={} points={}", customerId, orderId, amount);
    }

    /** 반품된 품목에 배분된 사용 포인트를 원장에 반환한다. */
    @Transactional
    public void refundUsedPointsForReturn(String customerId, int amount, Long returnId) {
        if (customerId == null || customerId.isBlank() || "GUEST".equals(customerId) || amount <= 0) return;
        record(customerId, amount, "반품 포인트 반환 (반품 " + returnId + ")", "MILEAGE");
        log.info("[Point] 반품 반환 customerId={} returnId={} points={}", customerId, returnId, amount);
    }

    private void record(String customerId, int change, String reason, String type) {
        FactCustomerPoint p = new FactCustomerPoint();
        p.setCustomerId(customerId);
        p.setPointChange(change);
        p.setReason(reason);
        p.setPointType(type);
        p.setTxnDate(LocalDateTime.now());
        pointRepository.save(p);
    }
}
