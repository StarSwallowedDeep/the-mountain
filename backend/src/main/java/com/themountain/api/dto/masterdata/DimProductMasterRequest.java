package com.themountain.api.dto.masterdata;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DimProductMasterRequest {
    @NotBlank(message = "styleCode은(는) 필수입니다.")
    @Size(max = 255, message = "styleCode은(는) 255자 이하여야 합니다.")
    private String styleCode;

    @NotBlank(message = "productName은(는) 필수입니다.")
    @Size(max = 255, message = "productName은(는) 255자 이하여야 합니다.")
    private String productName;

    @NotBlank(message = "season은(는) 필수입니다.")
    @Size(max = 255, message = "season은(는) 255자 이하여야 합니다.")
    private String season;

    @Size(max = 255, message = "brandLine은(는) 255자 이하여야 합니다.")
    private String brandLine;

    @Size(max = 500, message = "imageUrl은(는) 500자 이하여야 합니다.")
    private String imageUrl;

    private String detailDescription;

    @Size(max = 1000, message = "material은(는) 1000자 이하여야 합니다.")
    private String material;

    @Size(max = 100, message = "manufacturingCountry은(는) 100자 이하여야 합니다.")
    private String manufacturingCountry;

    @Size(max = 1000, message = "careMethod은(는) 1000자 이하여야 합니다.")
    private String careMethod;

}
