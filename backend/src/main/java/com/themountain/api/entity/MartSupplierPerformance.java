package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 도메인: K. 구매/발주
 * 원본 테이블: mart_supplier_performance
 */
@Data
@Entity
@Table(name = "mart_supplier_performance")
public class MartSupplierPerformance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "perf_id")
    private Long perfId;
    @Column(name = "supplier_id", nullable = false)
    private Long supplierId;
    @Column(name = "`year_month`", nullable = false)
    private String yearMonth;
    @Column(name = "on_time_rate")
    private BigDecimal onTimeRate;  // 납기준수율(%)
    @Column(name = "defect_rate")
    private BigDecimal defectRate;  // 불량률(%)
    @Column(name = "avg_lead_time_days")
    private Integer avgLeadTimeDays;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
