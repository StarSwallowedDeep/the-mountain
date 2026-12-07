package com.themountain.api.dto.claim;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ClaimInspectionRequest {
    @NotBlank(message = "검수 결과를 선택해 주세요.")
    @Pattern(regexp = "NORMAL|DEFECT", message = "검수 결과는 NORMAL 또는 DEFECT여야 합니다.")
    private String condition;
}
