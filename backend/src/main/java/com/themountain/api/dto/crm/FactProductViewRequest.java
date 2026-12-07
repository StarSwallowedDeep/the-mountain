package com.themountain.api.dto.crm;
import com.themountain.api.dto.DateRange;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactProductView;
import lombok.Data;
import java.time.LocalDateTime;

/** FactProductView 등록·수정 요청. 기존 Entity의 JSON 필드명과 타입 및 기본값을 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactProductViewRequest {
    private String sessionId;
    private String customerId;
    private String productId;
    @DateRange private LocalDateTime viewedAt;
    public FactProductView toEntity() {
        FactProductView entity = new FactProductView();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
