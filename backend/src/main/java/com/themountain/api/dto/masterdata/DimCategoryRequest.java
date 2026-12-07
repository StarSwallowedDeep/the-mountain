package com.themountain.api.dto.masterdata;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DimCategoryRequest {
    @NotBlank(message = "카테고리명을 입력해 주세요.")
    @Size(max = 255, message = "카테고리명은 255자 이하여야 합니다.")
    private String categoryName;

    @NotBlank(message = "카테고리 단계를 선택해 주세요.")
    @Pattern(regexp = "대|중|소", message = "카테고리 단계는 대, 중, 소 중 하나여야 합니다.")
    private String categoryLevel;

    private Long parentCategoryId;
}
