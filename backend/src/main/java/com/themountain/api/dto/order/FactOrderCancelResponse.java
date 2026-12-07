package com.themountain.api.dto.order;

import com.themountain.api.entity.FactOrderCancel;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** FactOrderCancel 조회 응답 DTO. 기존 Entity와 동일한 JSON 필드명을 유지한다. */
@Data
public class FactOrderCancelResponse {
    private Long cancelId;
    private String orderId;
    private String cancelType;
    private String claimReasonCd;
    private String claimReasonName;
    private String reasonDetail;
    private String requestedByType;
    private String requestedById;
    private LocalDateTime requestedAt;
    private String status;
    private LocalDateTime cancelledAt;
    private BigDecimal cancelAmount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactOrderCancelResponse from(FactOrderCancel entity) {
        FactOrderCancelResponse response = new FactOrderCancelResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
