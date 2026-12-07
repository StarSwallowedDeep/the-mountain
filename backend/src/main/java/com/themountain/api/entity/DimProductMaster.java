package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 상품 기본 정보
 *
 * 색상과 사이즈는 관리하지 않는다.
 * 실제 판매 SKU는 기존 DimProduct에서 관리한다.
 */
@Data
@Entity
@Table(name = "dim_product_master")
public class DimProductMaster {

    @Id
    @Column(name = "master_product_id", length = 50)
    private String masterProductId;

    @Column(name = "style_code", nullable = false)
    private String styleCode;

    @Column(name = "product_name", nullable = false)
    private String productName;

    @Column(name = "category_id", nullable = false)
    private Long categoryId;

    @Column(name = "season", nullable = false)
    private String season;

    @Column(name = "brand_line")
    private String brandLine;

    @Column(name = "brand_id", nullable = false)
    private Long brandId;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    // 상품 상세정보
    @Column(name = "detail_description", columnDefinition = "TEXT")
    private String detailDescription;

    @Column(name = "material", length = 1000)
    private String material;

    @Column(name = "manufacturing_country", length = 100)
    private String manufacturingCountry;

    @Column(name = "care_method", length = 1000)
    private String careMethod;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
