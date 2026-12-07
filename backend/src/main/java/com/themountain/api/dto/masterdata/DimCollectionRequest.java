package com.themountain.api.dto.masterdata;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DimCollectionRequest {
    @NotBlank(message = "collectionName은(는) 필수입니다.")
    @Size(max = 255, message = "collectionName은(는) 255자 이하여야 합니다.")
    private String collectionName;

    @NotBlank(message = "seasonId은(는) 필수입니다.")
    @Size(max = 255, message = "seasonId은(는) 255자 이하여야 합니다.")
    private String seasonId;

}
