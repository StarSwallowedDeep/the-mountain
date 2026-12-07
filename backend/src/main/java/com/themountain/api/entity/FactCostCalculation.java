package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: D. 상품기획 / MD / 원가
 * 원본 테이블: fact_cost_calculation
 */
@Data
@Entity
@Table(name = "fact_cost_calculation")
public class FactCostCalculation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cost_id")
    private Long costId;
    @Column(name = "product_id", nullable = false)
    private String productId;
    @Column(name = "category_id", nullable = false)
    private Long categoryId;
    @Column(name = "material_cost", nullable = false)
    private BigDecimal materialCost;
    @Column(name = "sub_material_cost", nullable = false)
    private BigDecimal subMaterialCost;
    @Column(name = "labor_cost", nullable = false)
    private BigDecimal laborCost;  // 임가공비
    @Column(name = "logistics_cost", nullable = false)
    private BigDecimal logisticsCost;
    @Column(name = "total_cost", nullable = false)
    private BigDecimal totalCost;
    @Column(name = "cost_date", nullable = false)
    private LocalDate costDate;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
