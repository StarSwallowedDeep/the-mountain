package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 프로모션 대상 상품 및 상품별 행사 가격.
 *
 * FIXED_PRICE 방식:
 * - salePrice에 해당 상품의 행사 판매 가격을 저장한다.
 *
 * PERCENTAGE 방식:
 * - DimPromotion.discountRate를 사용한다.
 * - salePrice는 null로 저장한다.
 *
 * 상품은 SKU가 아닌 상품 마스터 ID 기준으로 연결한다.
 */
@Data
@Entity
@Table(
    name = "dim_promotion_product",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_promotion_master_product",
            columnNames = {"promotion_id", "master_product_id"}
        )
    }
)
public class DimPromotionProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(
        name = "promotion_product_id",
        nullable = false
    )
    private Long promotionProductId;

    @Column(
        name = "promotion_id",
        nullable = false
    )
    private Long promotionId;

    /**
     * 상품 마스터 ID.
     * SKU ID를 저장하지 않는다.
     */
    @Column(
        name = "master_product_id",
        length = 50,
        nullable = false
    )
    private String masterProductId;

    /**
     * 상품별 고정 행사 판매 가격.
     * FIXED_PRICE 방식에서만 사용한다.
     */
    @Column(
        name = "sale_price",
        precision = 15,
        scale = 2
    )
    private BigDecimal salePrice;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
