package com.themountain.api.dto.product;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.DimProductOption;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DimProductOptionResponse {
    private Long optionId;
    private String masterProductId;
    private String skuProductId;
    private String skuCode;
    private String color;
    private String size;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DimProductOptionResponse from(DimProductOption entity) {
        DimProductOptionResponse response = new DimProductOptionResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
