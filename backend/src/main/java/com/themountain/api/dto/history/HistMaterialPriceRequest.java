package com.themountain.api.dto.history;
import com.themountain.api.dto.DateRange;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.HistMaterialPrice;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/** HistMaterialPrice 등록·수정 요청. 기존 Entity의 JSON 필드명과 타입 및 기본값을 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class HistMaterialPriceRequest {
    @NotNull(message = "materialId은(는) 필수입니다.")
    private Long materialId;
    @NotNull(message = "effectiveDate은(는) 필수입니다.")
    @DateRange(maxFutureDays = 1825) private LocalDate effectiveDate;
    @NotNull(message = "unitPrice은(는) 필수입니다.")
    @jakarta.validation.constraints.PositiveOrZero(message = "unitPrice은(는) 0 이상이어야 합니다.")
    private BigDecimal unitPrice;
    @NotBlank(message = "currency은(는) 필수입니다.")
    private String currency;
    public HistMaterialPrice toEntity() {
        HistMaterialPrice entity = new HistMaterialPrice();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
