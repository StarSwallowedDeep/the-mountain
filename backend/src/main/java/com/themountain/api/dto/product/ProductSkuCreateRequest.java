package com.themountain.api.dto.product;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductSkuCreateRequest {
    @NotEmpty(message = "하나 이상의 컬러를 선택해 주세요.")
    @Size(max = 50, message = "컬러는 한 번에 50개까지 생성할 수 있습니다.")
    private List<@NotBlank(message = "컬러 값은 비어 있을 수 없습니다.") @Size(max = 50) String> colors;

    @NotEmpty(message = "하나 이상의 사이즈를 선택해 주세요.")
    @Size(max = 50, message = "사이즈는 한 번에 50개까지 생성할 수 있습니다.")
    private List<@NotBlank(message = "사이즈 값은 비어 있을 수 없습니다.") @Size(max = 20) String> sizes;
}
