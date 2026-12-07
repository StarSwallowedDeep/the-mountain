package com.themountain.api.dto.report;

import lombok.Builder;
import lombok.Data;

/** 공장 성과 재계산 결과 요약 */
@Data
@Builder
public class FactoryPerformanceCalcResponse {
    private String yearMonth;

    // 만든 행 수(그 달에 생산 주문이 있는 공장 수)
    private int rowCount;

    // 완료된 LOT 가 없어 불량률이 비어 있는 공장 수
    private long noActualCount;
}
