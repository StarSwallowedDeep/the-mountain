package com.themountain.api.dto.crm;

import com.themountain.api.entity.HistDormancy;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.LocalDateTime;

/** HistDormancy 조회 응답 DTO. 기존 API JSON 필드명을 유지한다. */
@Data
public class HistDormancyResponse {
    private Long dormancyId;
    private String customerId;
    private String eventType;
    private LocalDateTime eventDt;
    private String reasonCd;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static HistDormancyResponse from(HistDormancy entity) {
        HistDormancyResponse response = new HistDormancyResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
