package com.themountain.api.dto.hr;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DimLeavePolicyRequest {

    @NotNull(message = "근속 시작 연수는 필수입니다.")
    @Min(value = 0, message = "근속 시작 연수는 0 이상이어야 합니다.")
    private Integer minYears;

    @Min(value = 1, message = "근속 종료 연수는 1 이상이어야 합니다.")
    private Integer maxYears;

    @NotNull(message = "부여일수는 필수입니다.")
    @Positive(message = "부여일수는 0보다 커야 합니다.")
    private BigDecimal grantDays;

    @NotBlank(message = "발생 방식은 필수입니다.")
    private String accrualType;
}