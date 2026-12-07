package com.themountain.api.dto.product;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DimProductOptionRequest {
    @NotBlank(message = "상품 마스터를 선택해 주세요.")
    @Size(max = 50, message = "상품 마스터 ID는 50자 이하여야 합니다.")
    private String masterProductId;

    @NotBlank(message = "연결할 SKU 상품을 선택해 주세요.")
    @Size(max = 50, message = "SKU 상품 ID는 50자 이하여야 합니다.")
    private String skuProductId;

    @NotBlank(message = "컬러를 선택해 주세요.")
    @Size(max = 50, message = "컬러는 50자 이하여야 합니다.")
    private String color;

    @NotBlank(message = "사이즈를 선택해 주세요.")
    @Size(max = 20, message = "사이즈는 20자 이하여야 합니다.")
    private String size;
}
