package com.themountain.api.dto.store;

import com.themountain.api.entity.FactStoreTarget;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.*;

/** FactStoreTarget 조회 응답 DTO. 기존 API JSON 필드명과 타입을 유지한다. */
@Data
public class FactStoreTargetResponse {
    private Long targetId;
    private Long storeId;
    private String storeName;
    private String yearMonth;
    private BigDecimal targetAmount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactStoreTargetResponse from(FactStoreTarget entity) {
        FactStoreTargetResponse response = new FactStoreTargetResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
