package com.themountain.api.dto.masterdata;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.DimFixedAsset;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class DimFixedAssetResponse {
    private String assetId;
    private String assetName;
    private String assetCategory;
    private Long orgId;
    private String orgName;
    private LocalDate acquisitionDate;
    private BigDecimal acquisitionCost;
    private Integer usefulLifeYears;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DimFixedAssetResponse from(DimFixedAsset entity) {
        DimFixedAssetResponse response = new DimFixedAssetResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
