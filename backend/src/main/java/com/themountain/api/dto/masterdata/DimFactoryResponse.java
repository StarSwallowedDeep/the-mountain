package com.themountain.api.dto.masterdata;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.DimFactory;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DimFactoryResponse {
    private Long factoryId;
    private String factoryName;
    private String country;
    private Integer capacity;
    private String specialty;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DimFactoryResponse from(DimFactory entity) {
        DimFactoryResponse response = new DimFactoryResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
