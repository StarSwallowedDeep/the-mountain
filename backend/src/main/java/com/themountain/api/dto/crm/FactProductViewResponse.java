package com.themountain.api.dto.crm;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactProductView;
import lombok.Data;
import java.time.LocalDateTime;

/** FactProductView 조회 응답. 기존 Entity의 JSON 필드명과 타입을 유지한다. */
@Data
public class FactProductViewResponse {
    private Long viewId;
    private String sessionId;
    private String customerId;
    private String productId;
    private String productName; // productId 옆 이름(ResponseNames가 채운다)
    private LocalDateTime viewedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactProductViewResponse from(FactProductView entity) {
        FactProductViewResponse response = new FactProductViewResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
