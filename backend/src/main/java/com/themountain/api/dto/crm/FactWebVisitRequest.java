package com.themountain.api.dto.crm;
import com.themountain.api.dto.DateRange;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactWebVisit;
import lombok.Data;
import java.time.LocalDateTime;

/** FactWebVisit 등록·수정 요청. 기존 Entity의 JSON 필드명과 타입 및 기본값을 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactWebVisitRequest {
    private String customerId;
    private String sessionId;
    @DateRange private LocalDateTime visitDate;
    private String channelId;
    private String utmSource;
    public FactWebVisit toEntity() {
        FactWebVisit entity = new FactWebVisit();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
