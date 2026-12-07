package com.themountain.api.dto.masterdata;
import com.themountain.api.dto.DateRange;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DimCouponRequest {
    @NotBlank(message = "couponName은(는) 필수입니다.")
    @Size(max = 255, message = "couponName은(는) 255자 이하여야 합니다.")
    private String couponName;

    @NotNull(message = "discountValue은(는) 필수입니다.")
    @Positive(message = "할인 금액은 0보다 커야 합니다.")
    private BigDecimal discountValue;

    @NotNull(message = "validFrom은(는) 필수입니다.")
    @DateRange(maxFutureDays = 1825) private LocalDate validFrom;

    @NotNull(message = "validTo은(는) 필수입니다.")
    @DateRange(maxFutureDays = 1825) private LocalDate validTo;

}
