package com.themountain.api.dto.masterdata;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.DimMaterial;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DimMaterialResponse {
    private Long materialId;
    private String materialName;
    private String materialType;
    private String functionality;
    private String grade;
    private Long supplierId;
    private String supplierName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DimMaterialResponse from(DimMaterial entity) {
        DimMaterialResponse response = new DimMaterialResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
