package com.themountain.api.dto.report;

import java.math.BigDecimal;
import java.time.LocalDate;

/** 매장 매출 다시 계산 결과 요약 */
public record StoreSalesCalcResponse(LocalDate date, int rowCount, BigDecimal totalSalesAmount) {
}