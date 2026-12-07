package com.themountain.api.dto.hr;

import com.themountain.api.entity.DimPosition;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.LocalDateTime;

/** DimPosition 조회 응답 DTO. 기존 API JSON 필드명을 유지한다. */
@Data
public class DimPositionResponse {
    private Long positionId;
    private String positionName;
    private Integer positionLevel;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DimPositionResponse from(DimPosition entity) {
        DimPositionResponse response = new DimPositionResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
