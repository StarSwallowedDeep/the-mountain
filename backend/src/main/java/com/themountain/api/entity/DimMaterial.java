package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: D. 상품기획 / MD / 원가
 * 원본 테이블: dim_material
 */
@Data
@Entity
@Table(name = "dim_material")
public class DimMaterial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "material_id")
    private Long materialId;
    @Column(name = "material_name", nullable = false)
    private String materialName;
    @Column(name = "material_type", nullable = false)
    private String materialType;  // 원단/충전재/부자재
    @Column(name = "functionality")
    private String functionality;  // 방수/방한/투습/통기성
    @Column(name = "grade")
    private String grade;  // 고어텍스 3레이어 등
    @Column(name = "supplier_id", nullable = false)
    private Long supplierId;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
