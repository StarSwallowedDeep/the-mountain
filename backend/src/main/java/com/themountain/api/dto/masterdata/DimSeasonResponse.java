package com.themountain.api.dto.masterdata;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.DimSeason;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DimSeasonResponse {
    private String seasonId;
    private String seasonName;
    private Integer year;
    private String half;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DimSeasonResponse from(DimSeason entity) {
        DimSeasonResponse response = new DimSeasonResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
