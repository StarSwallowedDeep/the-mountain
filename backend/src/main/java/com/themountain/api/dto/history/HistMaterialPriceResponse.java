package com.themountain.api.dto.history;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.HistMaterialPrice;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** HistMaterialPrice 조회 응답. 기존 Entity의 JSON 필드명과 타입을 유지한다. */
@Data
public class HistMaterialPriceResponse {
    private Long priceId;
    private Long materialId;
    private String materialName;
    private LocalDate effectiveDate;
    private BigDecimal unitPrice;
    private String currency;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static HistMaterialPriceResponse from(HistMaterialPrice entity) {
        HistMaterialPriceResponse response = new HistMaterialPriceResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
