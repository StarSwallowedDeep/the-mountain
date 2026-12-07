package com.themountain.api.dto.masterdata;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DimStoreRequest {
    @NotBlank(message = "storeName은(는) 필수입니다.")
    @Size(max = 255, message = "storeName은(는) 255자 이하여야 합니다.")
    private String storeName;

    @NotBlank(message = "channelId은(는) 필수입니다.")
    @Size(max = 255, message = "channelId은(는) 255자 이하여야 합니다.")
    private String channelId;

    @NotBlank(message = "region은(는) 필수입니다.")
    @Size(max = 255, message = "region은(는) 255자 이하여야 합니다.")
    private String region;

    @Size(max = 255, message = "storeGrade은(는) 255자 이하여야 합니다.")
    private String storeGrade;

}
