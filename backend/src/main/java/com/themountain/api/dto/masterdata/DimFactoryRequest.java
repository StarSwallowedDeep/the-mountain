package com.themountain.api.dto.masterdata;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DimFactoryRequest {
    @NotBlank(message = "factoryName은(는) 필수입니다.")
    @Size(max = 255, message = "factoryName은(는) 255자 이하여야 합니다.")
    private String factoryName;

    @NotBlank(message = "country은(는) 필수입니다.")
    @Size(max = 255, message = "country은(는) 255자 이하여야 합니다.")
    private String country;

    private Integer capacity;

    @Size(max = 255, message = "specialty은(는) 255자 이하여야 합니다.")
    private String specialty;

}
