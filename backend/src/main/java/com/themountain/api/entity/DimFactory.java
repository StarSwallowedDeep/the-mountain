package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: D. 상품기획 / MD / 원가
 * 원본 테이블: dim_factory
 */
@Data
@Entity
@Table(name = "dim_factory")
public class DimFactory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "factory_id")
    private Long factoryId;
    @Column(name = "factory_name", nullable = false)
    private String factoryName;
    @Column(name = "country", nullable = false)
    private String country;
    @Column(name = "capacity")
    private Integer capacity;  // 월 생산 가능 수량
    @Column(name = "specialty")
    private String specialty;  // 아우터전문/신발전문 등
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
