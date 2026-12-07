package com.themountain.api.dto.hr;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

/** 인원현황 스냅샷 생성 결과 요약 */
@Data
@Builder
public class SnapHeadcountGenerateResponse {
    private LocalDate snapshotDate;

    // 기준일에 재직한 직원 수
    private int employeeCount;

    // 생성된 행 수 (조직·직급·직무 조합)
    private int groupCount;

    // 생성된 행의 인원 합계
    private int totalHeadcount;

    // 조직·직급·직무 중 비어 있어 제외된 직원 수
    private int excludedCount;
}
