package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: M. 상품마스터 세분화 + 가격이력
 * 원본 테이블: dim_product_style
 */
@Data
@Entity
@Table(name = "dim_product_style")
public class DimProductStyle {

    @Id
    @Column(name = "style_code")
    private String styleCode;
    @Column(name = "style_name", nullable = false)
    private String styleName;
    @Column(name = "category_id", nullable = false)
    private Long categoryId;
    @Column(name = "brand_id", nullable = false)
    private Long brandId;
    @Column(name = "collection_id")
    private Long collectionId;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
