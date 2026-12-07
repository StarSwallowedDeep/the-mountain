package com.themountain.api.dto.promotion;
import com.themountain.api.dto.DateRange;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 프로모션 등록 및 수정 요청 DTO.
 *
 * FIXED_PRICE:
 * - 상품별 행사 가격을 개별 입력한다.
 * - discountRate는 null이어야 한다.
 *
 * PERCENTAGE:
 * - 등록된 상품에 동일한 할인율을 적용한다.
 * - discountRate에 할인율을 입력한다.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DimPromotionRequest {

    @NotBlank(message = "프로모션명은 필수입니다.")
    @Size(max = 200, message = "프로모션명은 200자 이하여야 합니다.")
    private String promotionName;

    /**
     * FIXED_PRICE 또는 PERCENTAGE
     */
    @NotBlank(message = "할인 방식을 선택해주세요.")
    @Pattern(
        regexp = "FIXED_PRICE|PERCENTAGE",
        message = "할인 방식은 FIXED_PRICE 또는 PERCENTAGE만 가능합니다."
    )
    private String promotionType;

    /**
     * 일괄 할인율.
     * PERCENTAGE 방식에서만 사용한다.
     * 예: 20.00 = 20% 할인
     */
    @DecimalMin(
        value = "0.01",
        message = "할인율은 0보다 커야 합니다."
    )
    @DecimalMax(
        value = "99.99",
        message = "할인율은 99.99% 이하여야 합니다."
    )
    @Digits(
        integer = 3,
        fraction = 2,
        message = "할인율은 소수점 둘째 자리까지 입력할 수 있습니다."
    )
    private BigDecimal discountRate;

    @NotNull(message = "행사 시작일은 필수입니다.")
    @DateRange(maxFutureDays = 1825) private LocalDate startDate;

    @NotNull(message = "행사 종료일은 필수입니다.")
    @DateRange(maxFutureDays = 1825) private LocalDate endDate;

    @Size(max = 5000, message = "설명은 5000자 이하여야 합니다.")
    private String description;

    @NotBlank(message = "활성 여부는 필수입니다.")
    @Pattern(
        regexp = "Y|N",
        message = "활성 여부는 Y 또는 N이어야 합니다."
    )
    private String isActive = "Y";
}
