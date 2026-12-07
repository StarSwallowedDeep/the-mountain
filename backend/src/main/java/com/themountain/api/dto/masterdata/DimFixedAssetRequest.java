package com.themountain.api.dto.masterdata;
import com.themountain.api.dto.DateRange;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DimFixedAssetRequest {
    @NotBlank(message = "assetName은(는) 필수입니다.")
    @Size(max = 255, message = "assetName은(는) 255자 이하여야 합니다.")
    private String assetName;

    @NotBlank(message = "assetCategory은(는) 필수입니다.")
    @Size(max = 30, message = "assetCategory은(는) 30자 이하여야 합니다.")
    private String assetCategory;

    @NotNull(message = "orgId은(는) 필수입니다.")
    private Long orgId;

    @NotNull(message = "acquisitionDate은(는) 필수입니다.")
    @DateRange private LocalDate acquisitionDate;

    @NotNull(message = "acquisitionCost은(는) 필수입니다.")
    private BigDecimal acquisitionCost;

    @NotNull(message = "usefulLifeYears은(는) 필수입니다.")
    private Integer usefulLifeYears;

}
