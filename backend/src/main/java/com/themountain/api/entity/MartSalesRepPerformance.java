package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 도메인: B. 영업기획 / 영업관리
 * 원본 테이블: mart_sales_rep_performance
 */
@Data
@Entity
@Table(name = "mart_sales_rep_performance")
public class MartSalesRepPerformance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "performance_id")
    private Long performanceId;
    @Column(name = "employee_id", nullable = false)
    private String employeeId;
    @Column(name = "`year_month`", nullable = false)
    private String yearMonth;
    @Column(name = "assigned_channel_id", nullable = false)
    private String assignedChannelId;
    @Column(name = "sales_amount", nullable = false)
    private BigDecimal salesAmount;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
