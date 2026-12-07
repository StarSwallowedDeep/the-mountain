package com.themountain.api.dto.production;

import com.themountain.api.entity.FactProductionLot;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactProductionLot 조회 응답 DTO. 기존 Entity와 동일한 JSON 필드명을 유지한다. */
@Data
public class FactProductionLotResponse {
    private String lotId;
    private String prodOrderId;
    private Integer lotQty;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactProductionLotResponse from(FactProductionLot entity) {
        FactProductionLotResponse response = new FactProductionLotResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
