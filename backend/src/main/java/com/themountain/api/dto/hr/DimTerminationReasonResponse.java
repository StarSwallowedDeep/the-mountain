package com.themountain.api.dto.hr;

import com.themountain.api.entity.DimTerminationReason;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.LocalDateTime;

/** DimTerminationReason 조회 응답 DTO. 기존 API JSON 필드명을 유지한다. */
@Data
public class DimTerminationReasonResponse {
    private String reasonCode;
    private String reasonName;
    private String category;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DimTerminationReasonResponse from(DimTerminationReason entity) {
        DimTerminationReasonResponse response = new DimTerminationReasonResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
