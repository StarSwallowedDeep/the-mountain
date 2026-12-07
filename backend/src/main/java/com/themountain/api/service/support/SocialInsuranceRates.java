package com.themountain.api.service.support;

import java.math.BigDecimal;
import java.util.Map;
import java.util.TreeMap;

/**
 * 4대보험 사업주 부담 요율표 (연도별 하드코딩).
 * 요율은 보통 매년 1월에 바뀌고, 보험료는 매월 급여에 이 요율을 곱해 계산한다.
 * 요율이 바뀌면 해당 연도 항목을 추가한다. 연도에 맞는 항목이 없으면 가장 가까운 이전 연도를 쓴다.
 */
public final class SocialInsuranceRates {

    /**
     * @param pension       국민연금 사업주 부담률 (보수월액 기준)
     * @param health        건강보험 사업주 부담률 (보수월액 기준)
     * @param longTermCare  장기요양보험료율 (건강보험료 대비)
     * @param employment    고용보험 사업주 부담률 (실업급여 0.9% + 고용안정·직업능력개발 0.25%, 150인 미만)
     * @param accident      산재보험료율 (업종별 평균 요율 가정)
     */
    public record Rates(int year, BigDecimal pension, BigDecimal health, BigDecimal longTermCare,
                        BigDecimal employment, BigDecimal accident) {}

    private static final TreeMap<Integer, Rates> BY_YEAR = new TreeMap<>(Map.of(
            2025, new Rates(2025, d("0.045"), d("0.03545"), d("0.1295"), d("0.0115"), d("0.0147")),
            2026, new Rates(2026, d("0.0475"), d("0.03595"), d("0.1314"), d("0.0115"), d("0.0147"))
    ));

    private SocialInsuranceRates() {}

    public static Rates of(int year) {
        Map.Entry<Integer, Rates> e = BY_YEAR.floorEntry(year);
        return e != null ? e.getValue() : BY_YEAR.firstEntry().getValue();
    }

    private static BigDecimal d(String v) {
        return new BigDecimal(v);
    }
}
