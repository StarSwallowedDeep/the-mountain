package com.themountain.api.dto.inventory;

import com.themountain.api.entity.FactDelivery;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactDelivery 조회 응답 DTO. 기존 Entity와 동일한 JSON 필드명을 유지한다. */
@Data
public class FactDeliveryResponse {
    private String deliveryId;
    private String orderId;
    private String carrier;
    private String trackingNo;
    private LocalDate shippedDate;
    private LocalDate deliveredDate;
    private String status;
    private String deliveryType;
    private String parentDeliveryId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactDeliveryResponse from(FactDelivery entity) {
        FactDeliveryResponse response = new FactDeliveryResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
