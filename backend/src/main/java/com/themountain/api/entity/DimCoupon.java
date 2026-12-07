package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: C. 이벤트 / 프로모션 기획
 * 원본 테이블: dim_coupon
 */
@Data
@Entity
@Table(name = "dim_coupon")
public class DimCoupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "coupon_id")
    private Long couponId;
    @Column(name = "coupon_name", nullable = false)
    private String couponName;
    @Column(name = "discount_value", nullable = false)
    private BigDecimal discountValue;
    // 누적 발급/사용 수량은 시스템이 갱신한다(AdminEventsService.issue, CouponService.useCoupon). 등록은 0으로 시작.
    @Column(name = "issue_count", nullable = false)
    private Integer issueCount = 0;
    @Column(name = "used_count", nullable = false)
    private Integer usedCount = 0;
    @Column(name = "valid_from", nullable = false)
    private LocalDate validFrom;
    @Column(name = "valid_to", nullable = false)
    private LocalDate validTo;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
