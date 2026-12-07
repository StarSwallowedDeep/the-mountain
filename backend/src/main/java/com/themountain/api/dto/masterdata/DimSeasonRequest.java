package com.themountain.api.dto.masterdata;

import jakarta.validation.constraints.NotBlank;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DimSeasonRequest {
    @Size(max = 255, message = "시즌명은 255자 이하여야 합니다.")
    @NotBlank(message = "seasonName은(는) 필수입니다.")
    private String seasonName;

    @NotNull(message = "시즌 연도는 필수입니다.")
    @Min(value = 2000, message = "시즌 연도는 2000년부터 입력할 수 있습니다.")
    @Max(value = 2099, message = "시즌 연도는 2099년까지 입력할 수 있습니다.")
    private Integer year;

    @NotNull(message = "시즌 구분은 필수입니다.")
    @Pattern(regexp = "(?i)\\s*(SS|FW)\\s*", message = "시즌 구분은 SS 또는 FW만 가능합니다.")
    private String half;
}
