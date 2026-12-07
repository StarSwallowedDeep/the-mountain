package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 상품 할인 프로모션 기본 정보.
 *
 * FIXED_PRICE: 상품별 행사 판매 가격 직접 지정
 * PERCENTAGE: 정상가 기준 일괄 할인율 적용
 *
 * 행사 대상 상품은 DimPromotionProduct에서 관리한다.
 */
@Data
@Entity
@Table(name = "dim_promotion")
public class DimPromotion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "promotion_id", nullable = false)
    private Long promotionId;

    @Column(name = "promotion_name", length = 200, nullable = false)
    private String promotionName;

    /**
     * FIXED_PRICE 또는 PERCENTAGE
     */
    @Column(name = "promotion_type", length = 20, nullable = false)
    private String promotionType;

    /**
     * PERCENTAGE 방식에서 사용하는 할인율.
     * 예: 20.00 = 20%
     * FIXED_PRICE 방식에서는 null.
     */
    @Column(name = "discount_rate", precision = 5, scale = 2)
    private BigDecimal discountRate;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "is_active", length = 1, nullable = false)
    private String isActive = "Y";

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
