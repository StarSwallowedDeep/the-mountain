package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 도메인: N. 주문/결제/환불/반품/교환
 * 원본 테이블: fact_sales_order
 */
@Data
@Entity
@Table(name = "fact_sales_order")
public class FactSalesOrder {

    @Id
    @Column(name = "order_id")
    private String orderId;
    @Column(name = "customer_id", nullable = false)
    private String customerId;
    @Column(name = "channel_id", nullable = false)
    private String channelId;
    @Column(name = "order_date", nullable = false)
    private LocalDateTime orderDate;
    @Column(name = "status", nullable = false)
    private String status;  // 결제완료/배송중/배송완료/구매확정/취소 + 반품·교환 클레임 상태
    @Column(name = "total_amount", nullable = false)
    private BigDecimal totalAmount;
    @Column(name = "coupon_amount")
    private BigDecimal couponAmount;  // 쿠폰 할인 금액
    @Column(name = "point_amount")
    private BigDecimal pointAmount;   // 포인트 사용 금액
    @Column(name = "net_amount")
    private BigDecimal netAmount;
    @Column(name = "shipping_fee")
    private BigDecimal shippingFee;
    @Column(name = "shipping_name", length = 50)
    private String shippingName;
    @Column(name = "shipping_phone", length = 20)
    private String shippingPhone;
    @Column(name = "shipping_address", length = 200)
    private String shippingAddress;
    @Column(name = "payment_method", length = 20)
    private String paymentMethod;
    @Column(name = "guest_email", length = 100)
    private String guestEmail;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
