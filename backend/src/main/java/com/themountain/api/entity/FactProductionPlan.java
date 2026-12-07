package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: D. 상품기획 / MD / 원가
 * 원본 테이블: fact_production_plan
 */
@Data
@Entity
@Table(name = "fact_production_plan")
public class FactProductionPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "plan_id")
    private Long planId;
    @Column(name = "product_id", nullable = false)
    private String productId;
    @Column(name = "factory_id", nullable = false)
    private Long factoryId;
    @Column(name = "planned_qty", nullable = false)
    private Integer plannedQty;
    @Column(name = "plan_date", nullable = false)
    private LocalDate planDate;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
