package com.themountain.api.dto.store;

import com.themountain.api.entity.FactStoreDaily;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.*;

/** FactStoreDaily 조회 응답 DTO. 기존 API JSON 필드명과 타입을 유지한다. */
@Data
public class FactStoreDailyResponse {
    private Long dailyId;
    private Long storeId;
    private String storeName;
    private LocalDate reportDate;
    private String openTime;
    private String closeTime;
    private Integer staffCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactStoreDailyResponse from(FactStoreDaily entity) {
        FactStoreDailyResponse response = new FactStoreDailyResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
