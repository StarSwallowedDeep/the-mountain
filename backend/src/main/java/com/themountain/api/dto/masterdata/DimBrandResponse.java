package com.themountain.api.dto.masterdata;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.DimBrand;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class DimBrandResponse {
    private Long brandId;
    private String brandName;
    private Long parentBrandId;
    private String parentBrandName;
    private String brandEngName;
    private String brandGroup;
    private BigDecimal sellFeeRate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DimBrandResponse from(DimBrand entity) {
        DimBrandResponse response = new DimBrandResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
