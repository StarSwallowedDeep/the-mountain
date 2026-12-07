package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: M. 상품마스터 세분화 + 가격이력
 * 원본 테이블: dim_product_size
 */
@Data
@Entity
@Table(name = "dim_product_size")
public class DimProductSize {

    @Id
    @Column(name = "size_id", nullable = false, length = 35)
    private String sizeId;
    @Column(name = "size_name", nullable = false)
    private String sizeName;
    @Column(name = "size_type", nullable = false)
    private String sizeType;  // 의류/신발
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
