package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 도메인: L. 생산 프로세스 확장
 * 원본 테이블: mart_factory_performance
 */
@Data
@Entity
@Table(name = "mart_factory_performance")
public class MartFactoryPerformance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "perf_id")
    private Long perfId;
    @Column(name = "factory_id", nullable = false)
    private Long factoryId;
    @Column(name = "`year_month`", nullable = false)
    private String yearMonth;
    @Column(name = "planned_qty", nullable = false)
    private Integer plannedQty;
    @Column(name = "actual_qty", nullable = false)
    private Integer actualQty;
    @Column(name = "defect_rate")
    private BigDecimal defectRate;
    @Column(name = "yield_rate")
    private BigDecimal yieldRate;  // 생산수율(%)
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
