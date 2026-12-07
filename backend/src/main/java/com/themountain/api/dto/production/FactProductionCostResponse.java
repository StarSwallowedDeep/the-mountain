package com.themountain.api.dto.production;

import com.themountain.api.entity.FactProductionCost;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** FactProductionCost 조회 응답 DTO. 기존 Entity와 동일한 JSON 필드명을 유지한다. */
@Data
public class FactProductionCostResponse {
    private Long costId;
    private String lotId;
    private BigDecimal materialCost;
    private BigDecimal laborCost;
    private BigDecimal overheadCost;
    private BigDecimal totalCost;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactProductionCostResponse from(FactProductionCost entity) {
        FactProductionCostResponse response = new FactProductionCostResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
