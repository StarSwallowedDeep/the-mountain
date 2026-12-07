package com.themountain.api.dto.report;

import lombok.Builder;
import lombok.Data;

/** 공급업체 성과 재계산 결과 요약 */
@Data
@Builder
public class SupplierPerformanceCalcResponse {
    private String yearMonth;

    // 만든 행 수(그 달에 입고가 있는 공급업체 수)
    private int rowCount;

    // 그 달 입고 건수 합계
    private long receiptCount;

    // 납기 예정일이 없어 납기준수율 계산에서 빠진 입고 건수
    private long undatedReceiptCount;
}
