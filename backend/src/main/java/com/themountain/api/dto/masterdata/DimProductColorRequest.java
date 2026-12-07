package com.themountain.api.dto.masterdata;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DimProductColorRequest {
    @NotBlank(message = "컬러명은 필수입니다.")
    @Size(max = 255, message = "컬러명은 255자 이하여야 합니다.")
    private String colorName;

    @NotBlank(message = "컬러 코드는 필수입니다.")
    @Pattern(regexp = "^#([0-9A-Fa-f]{3}|[0-9A-Fa-f]{6})$", message = "컬러 코드는 #RGB 또는 #RRGGBB 형식이어야 합니다.")
    @Size(max = 255, message = "컬러 코드는 255자 이하여야 합니다.")
    private String colorCode;
}
