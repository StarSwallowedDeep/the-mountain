package com.themountain.api.dto.masterdata;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.DimProductSize;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DimProductSizeResponse {
    private String sizeId;
    private String sizeName;
    private String sizeType;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DimProductSizeResponse from(DimProductSize entity) {
        DimProductSizeResponse response = new DimProductSizeResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
