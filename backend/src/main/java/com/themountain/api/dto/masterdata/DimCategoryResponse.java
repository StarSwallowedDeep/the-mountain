package com.themountain.api.dto.masterdata;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.DimCategory;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DimCategoryResponse {
    private Long categoryId;
    private String categoryName;
    private String categoryLevel;
    private Long parentCategoryId;
    private String parentCategoryName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DimCategoryResponse from(DimCategory entity) {
        DimCategoryResponse response = new DimCategoryResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
