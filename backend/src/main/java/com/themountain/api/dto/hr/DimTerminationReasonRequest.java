package com.themountain.api.dto.hr;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DimTerminationReasonRequest {

    @NotBlank(message = "퇴직 사유명은 필수입니다.")
    private String reasonName;

    @NotBlank(message = "퇴직 사유 분류는 필수입니다.")
    private String category;
}
