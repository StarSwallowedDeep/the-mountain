package com.themountain.api.dto.masterdata;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.DimProductMaster;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DimProductMasterResponse {
    private String masterProductId;
    private String styleCode;
    private String styleName;
    private String productName;
    private Long categoryId;
    private String categoryName;
    private String categoryPath;
    private String season;
    private String brandLine;
    private Long brandId;
    private String brandName;
    private String imageUrl;
    private String detailDescription;
    private String material;
    private String manufacturingCountry;
    private String careMethod;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DimProductMasterResponse from(DimProductMaster entity) {
        DimProductMasterResponse response = new DimProductMasterResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
