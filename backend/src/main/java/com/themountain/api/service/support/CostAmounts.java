package com.themountain.api.service.support;

import com.themountain.api.exception.BusinessRuleException;

import java.math.BigDecimal;

/** 비용 항목 금액 검증: 비어 있으면 0, 음수면 400. 합계 계산에서 공통으로 쓴다. */
public final class CostAmounts {
    private CostAmounts() {
    }

    public static BigDecimal nonNegative(BigDecimal value, String label) {
        if (value == null) return BigDecimal.ZERO;
        if (value.signum() < 0) {
            throw BusinessRuleException.badRequest(label + "은(는) 0 이상이어야 합니다.");
        }
        return value;
    }
}
