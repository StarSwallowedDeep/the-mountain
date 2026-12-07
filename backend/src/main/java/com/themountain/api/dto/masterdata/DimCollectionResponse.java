package com.themountain.api.dto.masterdata;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.DimCollection;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DimCollectionResponse {
    private Long collectionId;
    private String collectionName;
    private String seasonId;
    private String seasonName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DimCollectionResponse from(DimCollection entity) {
        DimCollectionResponse response = new DimCollectionResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
