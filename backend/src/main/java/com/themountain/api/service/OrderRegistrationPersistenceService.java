package com.themountain.api.service;

import com.themountain.api.entity.FactCart;
import com.themountain.api.entity.FactDelivery;
import com.themountain.api.entity.FactPayment;
import com.themountain.api.entity.FactSalesOrder;
import com.themountain.api.entity.FactSalesOrderItem;
import com.themountain.api.repository.FactDeliveryRepository;
import com.themountain.api.repository.FactPaymentRepository;
import com.themountain.api.repository.FactSalesOrderItemRepository;
import com.themountain.api.repository.FactSalesOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 주문 생성 과정에서 발생하는 주문상품·결제·배송 레코드 저장을 담당한다.
 * OrderService.placeOrder()의 기존 트랜잭션에 참여하며 독립 커밋하지 않는다.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderRegistrationPersistenceService {

    private final FactSalesOrderRepository orderRepository;
    private final FactSalesOrderItemRepository orderItemRepository;
    private final FactPaymentRepository paymentRepository;
    private final FactDeliveryRepository deliveryRepository;

    @Transactional(propagation = Propagation.MANDATORY)
    public void saveOrder(FactSalesOrder order) {
        orderRepository.save(order);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void saveOrderItems(
            String orderId,
            List<FactCart> cartItems,
            Map<String, BigDecimal> currentUnitPricesBySku,
            LocalDateTime now
    ) {
        for (FactCart cartItem : cartItems) {

            FactSalesOrderItem item = new FactSalesOrderItem();

            item.setOrderId(orderId);
            item.setProductId(cartItem.getProductId());
            item.setProductName(cartItem.getProductName());
            item.setColor(cartItem.getColor());
            item.setSize(cartItem.getSize());
            item.setQty(cartItem.getQty());

            // 주문 당시 실제 적용된 프로모션 판매가격 기록
            BigDecimal unitPrice =
                    currentUnitPricesBySku.get(
                            cartItem.getProductId()
                    );

            item.setUnitPrice(unitPrice);

            item.setAmount(
                    unitPrice.multiply(
                            BigDecimal.valueOf(cartItem.getQty())
                    )
            );

            item.setCreatedAt(now);
            item.setUpdatedAt(now);

            orderItemRepository.save(item);
        }
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void savePayment(
            String orderId,
            String paymentMethod,
            BigDecimal netAmount,
            LocalDateTime now
    ) {
        FactPayment payment = new FactPayment();

        payment.setOrderId(orderId);
        payment.setPaymentMethod(paymentMethod);
        payment.setAmount(netAmount);
        payment.setPaidAt(now);
        payment.setStatus("완료");
        payment.setInstallmentMonths(0);
        payment.setCreatedAt(now);
        payment.setUpdatedAt(now);

        paymentRepository.save(payment);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void createDelivery(String orderId, LocalDateTime now) {
        FactDelivery delivery = new FactDelivery();

        delivery.setDeliveryId(
                "DEL" + UUID.randomUUID()
                        .toString()
                        .replace("-", "")
                        .substring(0, 12)
                        .toUpperCase()
        );

        delivery.setOrderId(orderId);
        delivery.setStatus("준비중");
        delivery.setDeliveryType("NORMAL");
        delivery.setCreatedAt(now);
        delivery.setUpdatedAt(now);

        deliveryRepository.save(delivery);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public List<FactSalesOrderItem> findOrderItems(String orderId) {
        return orderItemRepository.findByOrderId(orderId);
    }
}
