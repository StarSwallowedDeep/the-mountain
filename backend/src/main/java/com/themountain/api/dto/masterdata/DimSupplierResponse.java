package com.themountain.api.dto.masterdata;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.DimSupplier;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DimSupplierResponse {
    private Long supplierId;
    private String supplierName;
    private String supplierType;
    private String country;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DimSupplierResponse from(DimSupplier entity) {
        DimSupplierResponse response = new DimSupplierResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
