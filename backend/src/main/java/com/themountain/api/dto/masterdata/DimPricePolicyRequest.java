package com.themountain.api.dto.masterdata;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DimPricePolicyRequest {
    @NotBlank(message = "policyName은(는) 필수입니다.")
    @Size(max = 255, message = "policyName은(는) 255자 이하여야 합니다.")
    private String policyName;

}
