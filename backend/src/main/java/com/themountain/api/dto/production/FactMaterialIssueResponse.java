package com.themountain.api.dto.production;

import com.themountain.api.entity.FactMaterialIssue;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactMaterialIssue 조회 응답 DTO. 기존 Entity와 동일한 JSON 필드명을 유지한다. */
@Data
public class FactMaterialIssueResponse {
    private Long issueId;
    private String lotId;
    private Long materialId;
    private String materialName;
    private String warehouseId;
    private String warehouseName;
    private BigDecimal issuedQty;
    private LocalDate issueDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactMaterialIssueResponse from(FactMaterialIssue entity) {
        FactMaterialIssueResponse response = new FactMaterialIssueResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
