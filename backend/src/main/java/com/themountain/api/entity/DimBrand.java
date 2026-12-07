package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.math.BigDecimal;

/**
 * 도메인: M. 상품마스터 세분화 + 가격이력
 * 원본 테이블: dim_brand
 */
@Data
@Entity
@Table(name = "dim_brand")
public class DimBrand {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "brand_id")
    private Long brandId;
    @Column(name = "brand_name", nullable = false)
    private String brandName;
    @Column(name = "parent_brand_id")
    private Long parentBrandId;
    @Column(name = "brand_eng_name")
    private String brandEngName;
    @Column(name = "brand_group")
    private String brandGroup;
    @Column(name = "sell_fee_rate")
    private BigDecimal sellFeeRate;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
