package com.themountain.api.dto.masterdata;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DimWarehouseRequest {
    @NotBlank(message = "warehouseName은(는) 필수입니다.")
    @Size(max = 255, message = "warehouseName은(는) 255자 이하여야 합니다.")
    private String warehouseName;

    @Size(max = 255, message = "region은(는) 255자 이하여야 합니다.")
    private String region;

    @NotBlank(message = "판매용 여부는 필수입니다.")
    @Pattern(regexp = "[YN]", message = "판매용 여부는 Y 또는 N이어야 합니다.")
    private String sellableYn = "Y";

    @Min(value = 1, message = "출고 우선순위는 1 이상이어야 합니다.")
    @Max(value = 9999, message = "출고 우선순위는 9999 이하여야 합니다.")
    private Integer shipPriority;
}
