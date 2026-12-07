package com.themountain.api.dto.report;

/** 영업 성과 다시 계산 결과 요약 (목표 달성률 + 담당자 성과) */
public record SalesPerformanceCalcResponse(
        String yearMonth,
        int quotaRowCount,
        int repPerformanceRowCount,
        int excludedOrgCount,
        int excludedChannelCount) {
}