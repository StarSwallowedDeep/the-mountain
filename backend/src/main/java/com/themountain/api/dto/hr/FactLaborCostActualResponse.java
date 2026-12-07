package com.themountain.api.dto.hr;

import com.themountain.api.entity.FactLaborCostActual;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** FactLaborCostActual 조회 응답 DTO. 기존 API JSON 필드명을 유지한다. */
@Data
public class FactLaborCostActualResponse {
    private Long actualId;
    private String yearMonth;
    private Long orgId;
    private String orgName;
    private BigDecimal actualLaborCost;
    private String costType;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactLaborCostActualResponse from(FactLaborCostActual entity) {
        FactLaborCostActualResponse response = new FactLaborCostActualResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
