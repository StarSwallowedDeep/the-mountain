package com.themountain.api.dto.inventory;

import com.themountain.api.entity.FactLogisticsCost;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** FactLogisticsCost 조회 응답 DTO. 기존 Entity와 동일한 JSON 필드명을 유지한다. */
@Data
public class FactLogisticsCostResponse {
    private Long costId;
    private String yearMonth;
    private String warehouseId;
    private String warehouseName;
    private String costType;
    private BigDecimal amount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactLogisticsCostResponse from(FactLogisticsCost entity) {
        FactLogisticsCostResponse response = new FactLogisticsCostResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
