package com.themountain.api.dto.inventory;

import com.themountain.api.entity.FactDeliveryTracking;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.LocalDateTime;

/** FactDeliveryTracking 조회 응답 DTO. 기존 Entity와 동일한 JSON 필드명을 유지한다. */
@Data
public class FactDeliveryTrackingResponse {
    private Long trackingId;
    private String deliveryId;
    private String status;
    private String location;
    private LocalDateTime trackedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactDeliveryTrackingResponse from(FactDeliveryTracking entity) {
        FactDeliveryTrackingResponse response = new FactDeliveryTrackingResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
