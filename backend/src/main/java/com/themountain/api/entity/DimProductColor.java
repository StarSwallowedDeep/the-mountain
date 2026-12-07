package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: M. 상품마스터 세분화 + 가격이력
 * 원본 테이블: dim_product_color
 */
@Data
@Entity
@Table(name = "dim_product_color")
public class DimProductColor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "color_id")
    private Long colorId;
    @Column(name = "color_name", nullable = false)
    private String colorName;
    @Column(name = "color_code", nullable = false)
    private String colorCode;  // HEX (#RGB 또는 #RRGGBB)
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
