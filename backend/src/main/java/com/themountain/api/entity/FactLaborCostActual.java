package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 도메인: A. HR / 인사
 * 원본 테이블: fact_labor_cost_actual
 */
@Data
@Entity
@Table(name = "fact_labor_cost_actual")
public class FactLaborCostActual {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "actual_id")
    private Long actualId;

    @Column(name = "`year_month`", nullable = false)
    private String yearMonth;  // YYYY-MM

    @Column(name = "org_id", nullable = false)
    private Long orgId;

    @Column(name = "actual_labor_cost", nullable = false)
    private BigDecimal actualLaborCost;

    @Column(name = "cost_type", nullable = false)
    private String costType;  // 급여/4대보험/복지비

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
