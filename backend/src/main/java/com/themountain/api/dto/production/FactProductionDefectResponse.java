package com.themountain.api.dto.production;

import com.themountain.api.entity.FactProductionDefect;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactProductionDefect 조회 응답 DTO. 기존 Entity와 동일한 JSON 필드명을 유지한다. */
@Data
public class FactProductionDefectResponse {
    private Long defectId;
    private String lotId;
    private Integer defectQty;
    private String defectType;
    private LocalDate defectDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactProductionDefectResponse from(FactProductionDefect entity) {
        FactProductionDefectResponse response = new FactProductionDefectResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
