package com.themountain.api.dto.masterdata;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.DimProduct;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DimProductResponse {
    private String productId;
    private String styleCode;
    private String styleName;
    private String productName;
    private Long categoryId;
    private String categoryName;
    private String categoryPath;
    private String season;
    private String color;
    private String size;
    private String brandLine;
    private Long brandId;
    private String brandName;
    private String imageUrl;
    private String statusCode;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DimProductResponse from(DimProduct entity) {
        DimProductResponse response = new DimProductResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
