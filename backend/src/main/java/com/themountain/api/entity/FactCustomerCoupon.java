package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: Q. 마케팅/CRM 퍼널
 * 원본 테이블: fact_customer_coupon
 */
@Data
@Entity
@Table(name = "fact_customer_coupon")
public class FactCustomerCoupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "customer_coupon_id")
    private Long customerCouponId;
    @Column(name = "customer_id", nullable = false)
    private String customerId;
    @Column(name = "coupon_id", nullable = false)
    private Long couponId;
    @Column(name = "issued_date", nullable = false)
    private LocalDate issuedDate;
    @Column(name = "used", nullable = false)
    private String used;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
