package com.themountain.api.dto.hr;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.entity.FactLaborCostPlan;
import com.themountain.api.dto.DtoEntityMapper;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

/** FactLaborCostPlan 등록 요청 DTO. PK는 서버/DB가 관리하고 기존 필드명을 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactLaborCostPlanRequest {
    @NotNull(message = "fiscalYear은(는) 필수입니다.")
    private Integer fiscalYear;

    @NotNull(message = "orgId은(는) 필수입니다.")
    private Long orgId;

    @NotNull(message = "plannedLaborCost은(는) 필수입니다.")
    @jakarta.validation.constraints.PositiveOrZero(message = "plannedLaborCost은(는) 0 이상이어야 합니다.")
    private BigDecimal plannedLaborCost;

    public FactLaborCostPlan toEntity() {
        FactLaborCostPlan entity = new FactLaborCostPlan();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
