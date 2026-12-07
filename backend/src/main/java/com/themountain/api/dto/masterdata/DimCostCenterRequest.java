package com.themountain.api.dto.masterdata;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DimCostCenterRequest {
    @NotBlank(message = "costCenterName은(는) 필수입니다.")
    @Size(max = 255, message = "costCenterName은(는) 255자 이하여야 합니다.")
    private String costCenterName;

    @NotNull(message = "orgId은(는) 필수입니다.")
    private Long orgId;

}
