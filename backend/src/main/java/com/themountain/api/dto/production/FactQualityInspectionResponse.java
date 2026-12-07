package com.themountain.api.dto.production;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactQualityInspection;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactQualityInspection 조회 응답. 기존 Entity의 JSON 필드명과 타입을 유지한다. */
@Data
public class FactQualityInspectionResponse {
    private Long inspectionId;
    private String lotId;
    private Integer inspectedQty;
    private Integer passedQty;
    private LocalDate inspectionDate;
    private String inspectorEmployeeId;
    private String inspectorEmployeeName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactQualityInspectionResponse from(FactQualityInspection entity) {
        FactQualityInspectionResponse response = new FactQualityInspectionResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
