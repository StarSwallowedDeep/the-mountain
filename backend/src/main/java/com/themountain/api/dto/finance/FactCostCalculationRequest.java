package com.themountain.api.dto.finance;
import com.themountain.api.dto.DateRange;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactCostCalculation;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/** FactCostCalculation 등록·수정 요청. 기존 Entity의 JSON 필드명과 타입 및 기본값을 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactCostCalculationRequest {
    @NotBlank(message = "productId은(는) 필수입니다.")
    private String productId;
    @NotNull(message = "materialCost은(는) 필수입니다.")
    @jakarta.validation.constraints.PositiveOrZero(message = "materialCost은(는) 0 이상이어야 합니다.")
    private BigDecimal materialCost;
    @NotNull(message = "subMaterialCost은(는) 필수입니다.")
    @jakarta.validation.constraints.PositiveOrZero(message = "subMaterialCost은(는) 0 이상이어야 합니다.")
    private BigDecimal subMaterialCost;
    @NotNull(message = "laborCost은(는) 필수입니다.")
    @jakarta.validation.constraints.PositiveOrZero(message = "laborCost은(는) 0 이상이어야 합니다.")
    private BigDecimal laborCost;
    @NotNull(message = "logisticsCost은(는) 필수입니다.")
    @jakarta.validation.constraints.PositiveOrZero(message = "logisticsCost은(는) 0 이상이어야 합니다.")
    private BigDecimal logisticsCost;
    @NotNull(message = "costDate은(는) 필수입니다.")
    @DateRange private LocalDate costDate;
    public FactCostCalculation toEntity() {
        FactCostCalculation entity = new FactCostCalculation();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
