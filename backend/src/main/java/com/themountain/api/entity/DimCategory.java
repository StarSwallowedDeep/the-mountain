package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: D. 상품기획 / MD / 원가
 * 원본 테이블: dim_category
 */
@Data
@Entity
@Table(name = "dim_category")
public class DimCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    private Long categoryId;
    @Column(name = "category_name", nullable = false)
    private String categoryName;  // 아우터/신발/가방/이너웨어/액세서리
    @Column(name = "category_level", nullable = false)
    private String categoryLevel;  // 대/중/소
    @Column(name = "parent_category_id")
    private Long parentCategoryId;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
