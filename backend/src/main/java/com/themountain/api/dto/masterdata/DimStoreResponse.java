package com.themountain.api.dto.masterdata;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.DimStore;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DimStoreResponse {
    private Long storeId;
    private String storeName;
    private String channelId;
    private String channelName;
    private String region;
    private String storeGrade;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DimStoreResponse from(DimStore entity) {
        DimStoreResponse response = new DimStoreResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
