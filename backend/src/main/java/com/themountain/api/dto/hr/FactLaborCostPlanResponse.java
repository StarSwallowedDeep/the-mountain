package com.themountain.api.dto.hr;

import com.themountain.api.entity.FactLaborCostPlan;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** FactLaborCostPlan 조회 응답 DTO. 기존 API JSON 필드명을 유지한다. */
@Data
public class FactLaborCostPlanResponse {
    private Long planId;
    private Integer fiscalYear;
    private Long orgId;
    private String orgName;
    private BigDecimal plannedLaborCost;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactLaborCostPlanResponse from(FactLaborCostPlan entity) {
        FactLaborCostPlanResponse response = new FactLaborCostPlanResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
