package com.themountain.api.dto;

/** Request DTO 검증에 공통으로 쓰는 정규식. */
public final class ValidationPatterns {
    /** 연월 "YYYY-MM" (월은 01~12) */
    public static final String YEAR_MONTH = "^\\d{4}-(0[1-9]|1[0-2])$";

    /** 소재 단위(공급업체 단가). admin/src/config/fieldOptions.js 의 MATERIAL_UNIT_OPTIONS 와 같은 값이어야 한다. */
    public static final String MATERIAL_UNIT = "^(m|개|kg|yd|롤|set)$";

    private ValidationPatterns() {}
}
