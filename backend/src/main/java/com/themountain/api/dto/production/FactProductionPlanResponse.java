package com.themountain.api.dto.production;

import com.themountain.api.entity.FactProductionPlan;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactProductionPlan 조회 응답 DTO. 기존 Entity와 동일한 JSON 필드명을 유지한다. */
@Data
public class FactProductionPlanResponse {
    private Long planId;
    private String productId;
    private String productName;
    private String productColor;
    private String productSize;
    private Long factoryId;
    private String factoryName;
    private Integer plannedQty;
    private LocalDate planDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactProductionPlanResponse from(FactProductionPlan entity) {
        FactProductionPlanResponse response = new FactProductionPlanResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
