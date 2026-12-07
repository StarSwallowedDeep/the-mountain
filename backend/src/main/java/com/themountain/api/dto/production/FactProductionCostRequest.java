package com.themountain.api.dto.production;

import com.themountain.api.entity.FactProductionCost;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.dto.DtoEntityMapper;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

/** 등록 요청 DTO. 자동 생성 PK는 요청에서 받지 않으며 기존 API 필드명은 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactProductionCostRequest {
    @NotBlank(message = "lotId은(는) 필수입니다.")
    @Size(max = 255, message = "lotId은(는) 255자 이하여야 합니다.")
    private String lotId;

    @NotNull(message = "materialCost은(는) 필수입니다.")
    @jakarta.validation.constraints.PositiveOrZero(message = "materialCost은(는) 0 이상이어야 합니다.")
    private BigDecimal materialCost;

    @NotNull(message = "laborCost은(는) 필수입니다.")
    @jakarta.validation.constraints.PositiveOrZero(message = "laborCost은(는) 0 이상이어야 합니다.")
    private BigDecimal laborCost;

    @NotNull(message = "overheadCost은(는) 필수입니다.")
    @jakarta.validation.constraints.PositiveOrZero(message = "overheadCost은(는) 0 이상이어야 합니다.")
    private BigDecimal overheadCost;

    public FactProductionCost toEntity() {
        FactProductionCost entity = new FactProductionCost();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
