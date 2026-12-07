package com.themountain.api.dto.promotion;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/** 쿠폰 발급 대상 요청. 기존 Map body의 targetType/targetValue 키를 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class IssueCouponRequest {
    private String targetType = "ALL";
    private String targetValue;
}
