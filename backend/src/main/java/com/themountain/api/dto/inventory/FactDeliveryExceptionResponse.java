package com.themountain.api.dto.inventory;

import com.themountain.api.entity.FactDeliveryException;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.LocalDateTime;

/** FactDeliveryException 조회 응답 DTO. 기존 Entity와 동일한 JSON 필드명을 유지한다. */
@Data
public class FactDeliveryExceptionResponse {
    private Long exceptionId;
    private String deliveryId;
    private String exceptionType;
    private String claimReasonCd;
    private String claimReasonName;
    private Integer attemptNo;
    private LocalDateTime occurredAt;
    private String resolution;
    private LocalDateTime resolvedAt;
    private String memo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactDeliveryExceptionResponse from(FactDeliveryException entity) {
        FactDeliveryExceptionResponse response = new FactDeliveryExceptionResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
