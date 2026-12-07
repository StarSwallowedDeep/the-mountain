package com.themountain.api.dto.masterdata;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DimMaterialRequest {
    @NotBlank(message = "materialName은(는) 필수입니다.")
    @Size(max = 255, message = "materialName은(는) 255자 이하여야 합니다.")
    private String materialName;

    @NotBlank(message = "materialType은(는) 필수입니다.")
    @Size(max = 255, message = "materialType은(는) 255자 이하여야 합니다.")
    private String materialType;

    @Size(max = 255, message = "functionality은(는) 255자 이하여야 합니다.")
    private String functionality;

    @Size(max = 255, message = "grade은(는) 255자 이하여야 합니다.")
    private String grade;

    @NotNull(message = "supplierId은(는) 필수입니다.")
    private Long supplierId;

}
