package com.themountain.api.dto.hr;

import java.math.BigDecimal;

/** 급여 인상률 계산 결과. 이전 급여가 없거나 0이면 increaseRate 는 null 이다. */
public record HistSalaryIncreaseRateResponse(BigDecimal previousSalary, BigDecimal increaseRate) {
}
