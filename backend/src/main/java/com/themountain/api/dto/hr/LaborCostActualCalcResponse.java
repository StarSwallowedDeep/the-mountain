package com.themountain.api.dto.hr;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

/** 인건비 실적 자동 계산 결과 요약 */
@Data
@Builder
public class LaborCostActualCalcResponse {
    private String yearMonth;

    // 해당 월에 재직한 직원 수
    private int employeeCount;

    // 급여 이력이 없어 급여가 0원으로 계산된 직원 수
    private int missingSalaryCount;

    // 조직이 없어 집계에서 제외된 직원 수
    private int noOrgCount;

    private int orgCount;
    private int rowCount;
    private BigDecimal totalAmount;
}
