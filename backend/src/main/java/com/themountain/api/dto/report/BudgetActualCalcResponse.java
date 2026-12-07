package com.themountain.api.dto.report;

/** 예산 실적·예산 대비 실적 다시 계산 결과 요약 */
public record BudgetActualCalcResponse(int fiscalYear, int budgetActualRowCount, int budgetVsActualRowCount) {
}