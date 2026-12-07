package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 도메인: H. 재무 / 회계
 * 원본 테이블: mart_profit_loss
 * 확정 전표를 (연월, 조직) 단위로 집계한 손익계산서. orgId 가 null 이면 전사 합계 행이다.
 */
@Data
@Entity
@Table(name = "mart_profit_loss")
public class MartProfitLoss {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "pl_id")
    private Long plId;

    @Column(name = "`year_month`", nullable = false)
    private String yearMonth;

    @Column(name = "org_id")
    private Long orgId;

    @Column(name = "revenue", nullable = false)
    private BigDecimal revenue = BigDecimal.ZERO;  // 매출액

    @Column(name = "cogs", nullable = false)
    private BigDecimal cogs = BigDecimal.ZERO;  // 매출원가

    @Column(name = "sga", nullable = false)
    private BigDecimal sga = BigDecimal.ZERO;  // 판관비

    @Column(name = "operating_profit", nullable = false)
    private BigDecimal operatingProfit = BigDecimal.ZERO;

    @Column(name = "non_operating_income", nullable = false)
    private BigDecimal nonOperatingIncome = BigDecimal.ZERO;  // 영업외수익

    @Column(name = "non_operating_expense", nullable = false)
    private BigDecimal nonOperatingExpense = BigDecimal.ZERO;  // 영업외비용

    @Column(name = "income_tax", nullable = false)
    private BigDecimal incomeTax = BigDecimal.ZERO;  // 법인세비용

    @Column(name = "net_income", nullable = false)
    private BigDecimal netIncome = BigDecimal.ZERO;  // 당기순이익

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
