package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 도메인: L. 생산 프로세스 확장
 * 원본 테이블: fact_production_cost
 */
@Data
@Entity
@Table(name = "fact_production_cost")
public class FactProductionCost {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cost_id")
    private Long costId;
    @Column(name = "lot_id", nullable = false)
    private String lotId;
    @Column(name = "material_cost", nullable = false)
    private BigDecimal materialCost;
    @Column(name = "labor_cost", nullable = false)
    private BigDecimal laborCost;
    @Column(name = "overhead_cost", nullable = false)
    private BigDecimal overheadCost;
    @Column(name = "total_cost", nullable = false)
    private BigDecimal totalCost;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
