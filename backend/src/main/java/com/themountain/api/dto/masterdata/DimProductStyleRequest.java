package com.themountain.api.dto.masterdata;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DimProductStyleRequest {
    @NotBlank(message = "styleName은(는) 필수입니다.")
    @Size(max = 255, message = "styleName은(는) 255자 이하여야 합니다.")
    private String styleName;

    @NotNull(message = "categoryId은(는) 필수입니다.")
    private Long categoryId;

    @NotNull(message = "brandId은(는) 필수입니다.")
    private Long brandId;

    private Long collectionId;

}
