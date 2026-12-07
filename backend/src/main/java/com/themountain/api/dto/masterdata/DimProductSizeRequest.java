package com.themountain.api.dto.masterdata;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DimProductSizeRequest {
    @NotBlank(message = "사이즈명은 필수입니다.")
    @Size(max = 30, message = "사이즈명은 30자 이하여야 합니다.")
    @Pattern(regexp = "[A-Za-z0-9 ]+", message = "사이즈명은 영문, 숫자, 공백만 사용할 수 있습니다.")
    private String sizeName;

    @NotBlank(message = "사이즈 유형은 필수입니다.")
    @Pattern(regexp = "의류|신발|기타", message = "사이즈 유형은 의류, 신발 또는 기타만 선택할 수 있습니다.")
    private String sizeType;
}
