package com.themountain.api.dto.report;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

/** 손익계산서 재계산 결과 요약 */
@Data
@Builder
public class ProfitLossCalcResponse {
    private String yearMonth;

    // 만든 행 수(전사 합계 1행 + 조직별 행)
    private int rowCount;

    // 전사 합계
    private BigDecimal totalRevenue;
    private BigDecimal totalNetIncome;

    // 집계에서 제외된 분개: 자산·부채·자본 계정과 손익 계정이지만 분류를 알 수 없는 계정
    private long excludedEntryCount;
    // 제외된 분개의 차변+대변 합계
    private BigDecimal excludedAmount;
    // 제외 건수 중 손익 계정인데 분류가 없어 빠진 건수(계정 분류를 보강해야 하는 건)
    private long unclassifiedEntryCount;
}
