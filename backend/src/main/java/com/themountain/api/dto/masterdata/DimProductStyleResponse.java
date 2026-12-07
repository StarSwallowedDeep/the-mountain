package com.themountain.api.dto.masterdata;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.DimProductStyle;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DimProductStyleResponse {
    private String styleCode;
    private String styleName;
    private Long categoryId;
    private String categoryName;
    private String categoryPath;
    private Long brandId;
    private String brandName;
    private Long collectionId;
    private String collectionName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DimProductStyleResponse from(DimProductStyle entity) {
        DimProductStyleResponse response = new DimProductStyleResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
