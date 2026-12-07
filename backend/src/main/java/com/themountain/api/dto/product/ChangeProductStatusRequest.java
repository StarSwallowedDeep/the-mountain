package com.themountain.api.dto.product;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

/** 상품 상태 변경 요청. 기존 JSON 필드명 statusCode를 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChangeProductStatusRequest {
    private String statusCode;
}
