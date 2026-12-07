package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: D. 상품기획 / MD / 원가
 * 원본 테이블: dim_supplier
 */
@Data
@Entity
@Table(name = "dim_supplier")
public class DimSupplier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "supplier_id")
    private Long supplierId;
    @Column(name = "supplier_name", nullable = false)
    private String supplierName;
    @Column(name = "supplier_type", nullable = false)
    private String supplierType;  // 원단/충전재/부자재/임가공
    @Column(name = "country")
    private String country;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
