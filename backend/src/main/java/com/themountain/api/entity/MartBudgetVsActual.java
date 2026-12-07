package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 도메인: H. 재무 / 회계
 * 원본 테이블: mart_budget_vs_actual
 */
@Data
@Entity
@Table(name = "mart_budget_vs_actual")
public class MartBudgetVsActual {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "budget_id")
    private Long budgetId;
    @Column(name = "fiscal_year", nullable = false)
    private Integer fiscalYear;
    @Column(name = "category", nullable = false)
    private String category;  // 매출/인건비/원가/마케팅비
    @Column(name = "planned_amount", nullable = false)
    private BigDecimal plannedAmount;
    @Column(name = "actual_amount", nullable = false)
    private BigDecimal actualAmount;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
