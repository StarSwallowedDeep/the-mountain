package com.themountain.api.dto.report;

import java.util.Map;

/** 고객 세그먼트 다시 계산 결과 요약 */
public record CustomerSegmentCalcResponse(int customerCount, int failedCount, Map<String, Integer> segmentCounts) {
}