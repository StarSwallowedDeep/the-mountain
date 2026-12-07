package com.themountain.api.dto.procurement;

import com.themountain.api.entity.HistSupplierPrice;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** HistSupplierPrice 조회 응답 DTO. 기존 Entity와 동일한 JSON 필드명을 유지한다. */
@Data
public class HistSupplierPriceResponse {
    private Long priceId;
    private Long supplierId;
    private String supplierName;
    private Long materialId;
    private String materialName;
    private LocalDate effectiveDate;
    private BigDecimal unitPrice;
    private String unit;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static HistSupplierPriceResponse from(HistSupplierPrice entity) {
        HistSupplierPriceResponse response = new HistSupplierPriceResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
