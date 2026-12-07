package com.themountain.api.dto.hr;

import com.themountain.api.entity.DimJob;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.LocalDateTime;

/** DimJob 조회 응답 DTO. 기존 API JSON 필드명을 유지한다. */
@Data
public class DimJobResponse {
    private Long jobId;
    private String jobName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DimJobResponse from(DimJob entity) {
        DimJobResponse response = new DimJobResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
