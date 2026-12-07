package com.themountain.api.dto.hr;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/** 입사일 기준 연차 기간의 부여·사용·잔여 현황 */
@Data
@Builder
public class LeaveBalanceResponse {
    private String employeeId;

    // 기준일
    private LocalDate asOfDate;

    // N년차 (입사 첫 해 = 1년차)
    private int tenureYear;

    // 기준일이 속한 연차 기간 (입사 기념일 기준)
    private LocalDate periodStart;
    private LocalDate periodEnd;

    private BigDecimal grantedDays;
    private BigDecimal usedDays;
    private BigDecimal remainingDays;
}