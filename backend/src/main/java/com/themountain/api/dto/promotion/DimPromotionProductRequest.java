package com.themountain.api.dto.promotion;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 프로모션 대상 상품 등록 요청 DTO.
 *
 * FIXED_PRICE:
 * - salePrice에 상품별 행사 판매 가격을 입력한다.
 *
 * PERCENTAGE:
 * - 프로모션에 설정된 discountRate를 사용한다.
 * - salePrice는 입력하지 않는다.
 *
 * 상품 연결은 masterProductId 기준으로 한다.
 * SKU ID는 사용할 수 없다.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DimPromotionProductRequest {

    @NotBlank(message = "상품 마스터 ID는 필수입니다.")
    @Size(max = 50)
    private String masterProductId;

    /**
     * FIXED_PRICE 방식에서 사용하는 행사 판매 가격.
     * PERCENTAGE 방식에서는 null.
     */
    @DecimalMin(
        value = "0.01",
        message = "행사 판매 가격은 0보다 커야 합니다."
    )
    @Digits(
        integer = 13,
        fraction = 2,
        message = "행사 판매 가격은 소수점 둘째 자리까지 입력할 수 있습니다."
    )
    private BigDecimal salePrice;
}
