package com.themountain.api.dto.crm;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactWebVisit;
import lombok.Data;
import java.time.LocalDateTime;

/** FactWebVisit 조회 응답. 기존 Entity의 JSON 필드명과 타입을 유지한다. */
@Data
public class FactWebVisitResponse {
    private Long visitId;
    private String customerId;
    private String sessionId;
    private LocalDateTime visitDate;
    private String channelId;
    private String channelName;
    private String utmSource;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactWebVisitResponse from(FactWebVisit entity) {
        FactWebVisitResponse response = new FactWebVisitResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
