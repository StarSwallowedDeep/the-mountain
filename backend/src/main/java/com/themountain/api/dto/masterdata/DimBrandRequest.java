package com.themountain.api.dto.masterdata;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DimBrandRequest {
    @NotBlank(message = "brandName은(는) 필수입니다.")
    @Size(max = 255, message = "brandName은(는) 255자 이하여야 합니다.")
    private String brandName;

    private Long parentBrandId;

    @Size(max = 255, message = "brandEngName은(는) 255자 이하여야 합니다.")
    private String brandEngName;

    @Size(max = 255, message = "brandGroup은(는) 255자 이하여야 합니다.")
    private String brandGroup;

    @DecimalMin(value = "0", message = "수수료율은 0 이상이어야 합니다.")
    @DecimalMax(value = "100", message = "수수료율은 100 이하여야 합니다.")
    private BigDecimal sellFeeRate;

}
