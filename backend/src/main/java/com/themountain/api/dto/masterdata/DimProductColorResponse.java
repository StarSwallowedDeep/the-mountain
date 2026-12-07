package com.themountain.api.dto.masterdata;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.DimProductColor;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DimProductColorResponse {
    private Long colorId;
    private String colorName;
    private String colorCode;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DimProductColorResponse from(DimProductColor entity) {
        DimProductColorResponse response = new DimProductColorResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
