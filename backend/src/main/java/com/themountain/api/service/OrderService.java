package com.themountain.api.service;

import com.themountain.api.dto.order.OrderSummaryResponse;
import com.themountain.api.dto.order.PlaceOrderRequest;
import com.themountain.api.dto.order.PlaceOrderResponse;
import com.themountain.api.entity.FactCart;
import com.themountain.api.entity.FactSalesOrder;
import com.themountain.api.entity.FactSalesOrderItem;
import com.themountain.api.repository.FactCartRepository;
import com.themountain.api.repository.FactSalesOrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.themountain.api.exception.BusinessRuleException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import com.themountain.api.service.support.OrderStatus;
import com.themountain.api.service.support.ChannelDefaults;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {

    private static final BigDecimal FREE_SHIPPING_THRESHOLD =
            new BigDecimal("70000");

    private static final BigDecimal SHIPPING_FEE =
            new BigDecimal("3000");

    private static final String DEFAULT_CHANNEL_ID = ChannelDefaults.ONLINE;

    private static final String PROMOTION_DISCOUNT_TYPE = OrderDiscountService.PROMOTION_TYPE;

    private final FactCartRepository cartRepository;
    private final FactSalesOrderRepository orderRepository;

    private final PointService pointService;
    private final CouponService couponService;
    private final InventoryService inventoryService;
    private final OrderSummaryQueryService orderSummaryQueryService;
    private final OrderDiscountService orderDiscountService;
    private final OrderStatusHistoryService orderStatusHistoryService;
    private final OrderPricingService orderPricingService;
    private final CustomerGradeService customerGradeService;
    private final SalesRecordingService salesRecordingService;
    private final OrderRegistrationPersistenceService orderRegistrationPersistenceService;

    @Transactional
    public PlaceOrderResponse placeOrder(
            String customerId,
            PlaceOrderRequest req
    ) {
        boolean isGuest = customerId == null || customerId.isBlank();

        // 1. 장바구니 담김 아이템 조회
        List<FactCart> cartItems;

        if (!isGuest) {
            cartItems = cartRepository.findByCustomerIdAndStatusForUpdate(
                    customerId,
                    "담김"
            );
        } else if (req.getGuestId() != null && !req.getGuestId().isBlank()) {
            cartItems = cartRepository.findByGuestIdAndStatusForUpdate(
                    req.getGuestId(),
                    "담김"
            );
        } else {
            cartItems = List.of();
        }

        if (cartItems.isEmpty()) {
            throw BusinessRuleException.badRequest("장바구니에 상품이 없습니다.");
        }

        // 1-1. 재고 수량 및 정상가·프로모션 가격 검증
        OrderPricingResult pricingResult =
                orderPricingService.prepareOrderPricing(cartItems);
        Map<String, Integer> required = pricingResult.required();
        Map<String, BigDecimal> regularPricesBySku = pricingResult.regularPricesBySku();
        Map<String, BigDecimal> currentUnitPricesBySku = pricingResult.currentUnitPricesBySku();

        // 2. 주문 시점의 최종 판매가격으로 상품 합계 계산
        BigDecimal totalAmount = cartItems.stream()
                .map(item ->
                        currentUnitPricesBySku
                                .get(item.getProductId())
                                .multiply(BigDecimal.valueOf(item.getQty()))
                )
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 배송비 계산
        BigDecimal shippingFee =
                totalAmount.compareTo(FREE_SHIPPING_THRESHOLD) >= 0
                        ? BigDecimal.ZERO
                        : SHIPPING_FEE;

        // 3. 쿠폰 사용 검증
        BigDecimal couponAmount = BigDecimal.ZERO;
        BigDecimal pointAmount = BigDecimal.ZERO;
        Long couponId = req.getCouponId();

        if (!isGuest && couponId != null) {

            couponAmount = couponService.validateCoupon(
                    customerId,
                    couponId
            );
            // 쿠폰 금액이 상품 합계보다 크면 합계까지만 할인한다(그래야 주문·환불 기록이 실제 할인과 맞는다).
            couponAmount = couponAmount.min(totalAmount);

        } else {
            couponId = null;
        }

        // 4. 포인트 사용 검증 (쿠폰 적용 후 남은 결제금액까지만 사용 가능)
        if (!isGuest && req.getPointAmount() != null) {

            if (req.getPointAmount().compareTo(BigDecimal.ZERO) < 0) {
                throw BusinessRuleException.badRequest(
                        "사용 포인트는 0보다 작을 수 없습니다."
                );
            }

            if (req.getPointAmount().compareTo(BigDecimal.ZERO) > 0) {
                pointAmount = req.getPointAmount();

                if (pointAmount.stripTrailingZeros().scale() > 0) {
                    throw BusinessRuleException.badRequest(
                            "포인트는 1P 단위로 사용할 수 있습니다."
                    );
                }

                BigDecimal payableBeforePoint = totalAmount
                        .add(shippingFee)
                        .subtract(couponAmount)
                        .max(BigDecimal.ZERO);

                if (pointAmount.compareTo(payableBeforePoint) > 0) {
                    throw BusinessRuleException.badRequest(
                            "사용 포인트가 결제할 금액보다 큽니다. 최대 "
                                    + payableBeforePoint.toPlainString() + "P까지 사용할 수 있습니다."
                    );
                }

                pointService.use(
                        customerId,
                        pointAmount.intValueExact()
                );
            }
        }

        // 5. 최종 결제금액 계산
        BigDecimal netAmount = totalAmount
                .add(shippingFee)
                .subtract(couponAmount)
                .subtract(pointAmount);

        if (netAmount.compareTo(BigDecimal.ZERO) < 0) {
            netAmount = BigDecimal.ZERO;
        }

        String orderId = "ORD"
                + UUID.randomUUID()
                        .toString()
                        .replace("-", "")
                        .substring(0, 12)
                        .toUpperCase();

        LocalDateTime now = LocalDateTime.now();

        // 6. 주문 생성
        FactSalesOrder order = new FactSalesOrder();

        order.setOrderId(orderId);
        order.setCustomerId(isGuest ? "GUEST" : customerId);
        order.setChannelId(DEFAULT_CHANNEL_ID);
        order.setOrderDate(now);
        order.setStatus(OrderStatus.PAID);
        order.setTotalAmount(totalAmount);
        order.setShippingFee(shippingFee);
        order.setCouponAmount(couponAmount);
        order.setPointAmount(pointAmount);
        order.setNetAmount(netAmount);
        order.setShippingName(req.getShippingName());
        order.setShippingPhone(req.getShippingPhone());
        order.setShippingAddress(req.getShippingAddress());
        order.setPaymentMethod(req.getPaymentMethod());

        if (isGuest && req.getGuestEmail() != null) {
            order.setGuestEmail(req.getGuestEmail());
        }

        order.setCreatedAt(now);
        order.setUpdatedAt(now);

        orderRegistrationPersistenceService.saveOrder(order);

        // 7. 주문 상품 생성
        orderRegistrationPersistenceService.saveOrderItems(
                orderId,
                cartItems,
                currentUnitPricesBySku,
                now
        );

        // 8. 결제 생성
        orderRegistrationPersistenceService.savePayment(
                orderId,
                req.getPaymentMethod(),
                netAmount,
                now
        );

        // 9. 재고 예약
        inventoryService.reserveStock(orderId, required, now);

        // 10. 배송 생성
        orderRegistrationPersistenceService.createDelivery(orderId, now);

        // 실제 출고는 배송 시작 시 DeliveryScheduler에서 처리한다.

        // 11. 장바구니 주문 전환
        cartItems.forEach(item -> {
            item.setStatus("주문전환");
            item.setUpdatedAt(now);
            cartRepository.save(item);
        });

        // 12. 고객 등급 재계산
        if (!isGuest) {
            customerGradeService.recalculateCustomerGradeInTransaction(customerId);
        }

        // 13. 쿠폰 사용 처리
        final Long finalCouponId = couponId;

        if (!isGuest && finalCouponId != null) {
            couponService.useCoupon(
                    customerId,
                    finalCouponId,
                    orderId
            );
        }

        // 14. 할인 내역 기록
        List<FactSalesOrderItem> savedItems =
                orderRegistrationPersistenceService.findOrderItems(orderId);

        orderDiscountService.recordDiscounts(
                savedItems,
                regularPricesBySku,
                couponAmount,
                pointAmount,
                totalAmount,
                now,
                PROMOTION_DISCOUNT_TYPE
        );

        // 15. 주문 상태 이력 기록
        orderStatusHistoryService.recordOrderStatusHist(
                orderId,
                null,
                OrderStatus.PAID,
                "CUSTOMER",
                isGuest ? null : customerId,
                now
        );

        log.info("[Order] 주문 생성 orderId={} customerId={} items={} total={} shipping={} coupon={} point={} net={}",
                orderId, isGuest ? "GUEST" : customerId, cartItems.size(),
                totalAmount, shippingFee, couponAmount, pointAmount, netAmount);

        return PlaceOrderResponse.builder()
                .orderId(orderId)
                .status(OrderStatus.PAID)
                .netAmount(netAmount)
                .message("주문이 완료되었습니다.")
                .isGuest(isGuest)
                .build();
    }

    /**
     * 구매확정 처리
     */
    @Transactional
    public void confirmPurchase(String orderId, String customerId) {

        if (customerId == null || customerId.isBlank()) {
            throw BusinessRuleException.notFound(
                    "주문 정보를 찾을 수 없습니다."
            );
        }

        // 주문 조회 (동시 구매확정으로 포인트가 두 번 적립되지 않도록 주문 행을 잠근다)
        FactSalesOrder order = orderRepository.findByOrderIdForUpdate(orderId)
                .orElseThrow(() -> BusinessRuleException.notFound(
                        "주문 정보를 찾을 수 없습니다."
                ));

        // 본인 주문인지 확인
        if (!customerId.equals(order.getCustomerId())) {
            throw BusinessRuleException.notFound(
                    "주문 정보를 찾을 수 없습니다."
            );
        }

        String currentStatus = order.getStatus();

        // 이미 구매확정된 주문인지 확인
        if (OrderStatus.CONFIRMED.equals(currentStatus)) {
            throw BusinessRuleException.badRequest(
                    "이미 구매확정된 주문입니다."
            );
        }

        // 배송완료 또는 교환완료 상태에서만 구매확정 가능
        if (!OrderStatus.DELIVERED.equals(currentStatus)
                && !OrderStatus.EXCHANGE_COMPLETED.equals(currentStatus)) {
            throw BusinessRuleException.badRequest(
                    "배송완료된 주문만 구매확정할 수 있습니다."
            );
        }

        LocalDateTime now = LocalDateTime.now();

        // 주문 상태 변경
        order.setStatus(OrderStatus.CONFIRMED);
        order.setUpdatedAt(now);

        orderRepository.save(order);

        // 주문 상태 변경 이력 기록
        orderStatusHistoryService.recordOrderStatusHist(
                orderId,
                currentStatus,
                OrderStatus.CONFIRMED,
                "CUSTOMER",
                customerId,
                now
        );

        // 판매 실적 기록(자동 구매확정과 같은 코드). 주문 행을 잠그고 있는 같은 트랜잭션이고 중복은 품목 키로 막는다.
        salesRecordingService.recordConfirmedOrder(orderId);

        // 고객 등급 재계산
        customerGradeService.recalculateCustomerGradeInTransaction(customerId);
        log.info("[Order] 구매확정 orderId={} customerId={} {} -> 구매확정", orderId, customerId, currentStatus);

        // 포인트 적립(등급별 적립률, 배송비·환불 제외, 주문당 1회)
        pointService.earnForConfirmedOrder(order);
    }

    /**
     * 비회원 주문 조회
     */
    @Transactional(readOnly = true)
    public OrderSummaryResponse getGuestOrder(
            String orderId,
            String email
    ) {
        FactSalesOrder order =
                orderRepository.findByOrderIdAndGuestEmail(orderId, email)
                        .orElseThrow(() -> BusinessRuleException.notFound(
                                "주문 정보를 찾을 수 없습니다. 주문번호와 이메일을 확인해주세요."
                        ));

        OrderSummaryResponse summary = orderSummaryQueryService.buildSummary(order, PROMOTION_DISCOUNT_TYPE);
        orderSummaryQueryService.fillBrandNames(List.of(summary));
        return summary;
    }

    /**
     * 회원 주문 목록 조회
     */
    @Transactional(readOnly = true)
    public List<OrderSummaryResponse> getOrders(String customerId) {
        List<OrderSummaryResponse> summaries = orderRepository
                .findByCustomerIdOrderByOrderDateDesc(customerId)
                .stream()
                .map(order -> orderSummaryQueryService.buildSummary(order, PROMOTION_DISCOUNT_TYPE))
                .collect(Collectors.toList());
        orderSummaryQueryService.fillBrandNames(summaries);
        return summaries;
    }

    /** 클레임 완료 후 고객 등급을 재산정한다. */
    @Transactional
    public void recalculateCustomerGrade(String customerId) {
        if (customerId != null
                && !customerId.isBlank()
                && !"GUEST".equals(customerId)) {
            customerGradeService.recalculateCustomerGradeInTransaction(customerId);
        }
    }


}
