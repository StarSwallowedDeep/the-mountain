package com.themountain.api.dto.store;

import com.themountain.api.entity.FactStoreFootfall;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.*;

/** FactStoreFootfall 조회 응답 DTO. 기존 API JSON 필드명과 타입을 유지한다. */
@Data
public class FactStoreFootfallResponse {
    private Long footfallId;
    private Long storeId;
    private String storeName;
    private LocalDate visitDate;
    private Integer visitorCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactStoreFootfallResponse from(FactStoreFootfall entity) {
        FactStoreFootfallResponse response = new FactStoreFootfallResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
