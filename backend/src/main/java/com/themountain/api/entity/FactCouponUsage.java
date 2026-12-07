package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: C. 이벤트 / 프로모션 기획
 * 원본 테이블: fact_coupon_usage
 */
@Data
@Entity
@Table(name = "fact_coupon_usage")
public class FactCouponUsage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "usage_id")
    private Long usageId;
    @Column(name = "coupon_id", nullable = false)
    private Long couponId;
    @Column(name = "customer_id", nullable = false)
    private String customerId;
    @Column(name = "order_id")
    private String orderId;
    @Column(name = "used_date", nullable = false)
    private LocalDate usedDate;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
