package com.themountain.api.dto.production;

import com.themountain.api.entity.FactMaterialReturn;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactMaterialReturn 조회 응답 DTO. 기존 Entity와 동일한 JSON 필드명을 유지한다. */
@Data
public class FactMaterialReturnResponse {
    private Long returnId;
    private String lotId;
    private Long materialId;
    private String materialName;
    private String warehouseId;
    private String warehouseName;
    private BigDecimal returnedQty;
    private LocalDate returnDate;
    private String reason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactMaterialReturnResponse from(FactMaterialReturn entity) {
        FactMaterialReturnResponse response = new FactMaterialReturnResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
