package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: D. 상품기획 / MD / 원가
 * 원본 테이블: dim_product
 */
@Data
@Entity
@Table(name = "dim_product")
public class DimProduct {

    @Id
    @Column(name = "product_id")
    private String productId;
    @Column(name = "style_code", nullable = false)
    private String styleCode;
    @Column(name = "product_name", nullable = false)
    private String productName;
    @Column(name = "category_id", nullable = false)
    private Long categoryId;
    @Column(name = "season", nullable = false)
    private String season;  // 25SS/25FW
    @Column(name = "color")
    private String color;
    @Column(name = "size")
    private String size;
    @Column(name = "brand_line")
    private String brandLine;
    @Column(name = "brand_id", nullable = false)
    private Long brandId;  // 스타일의 브랜드를 서버가 물려받는다
    @Column(name = "image_url", length = 500)
    private String imageUrl;  // 상품 이미지 경로 (/uploads/products/{filename} 또는 외부 URL)
    @Column(name = "status_code")
    private String statusCode;  // 판매 상태 문자열 (판매중/품절/단종/입고예정)

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
