package com.themountain.api.dto.hr;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DimPositionRequest {

    @NotBlank(message = "직급명은 필수입니다.")
    private String positionName;

    @NotNull(message = "직급 레벨은 필수입니다.")
    private Integer positionLevel;
}
