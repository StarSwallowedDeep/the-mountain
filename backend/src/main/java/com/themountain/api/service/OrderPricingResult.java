package com.themountain.api.service;

import java.math.BigDecimal;
import java.util.Map;

/** 주문 처리 내부에서 사용하는 SKU별 가격 및 재고 계산 결과. */
record OrderPricingResult(
        Map<String, Integer> required,
        Map<String, BigDecimal> regularPricesBySku,
        Map<String, BigDecimal> currentUnitPricesBySku
) {
}
