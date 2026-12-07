package com.themountain.api.dto.order;

import com.themountain.api.entity.FactRefund;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactRefund 조회 응답 DTO. 기존 Entity와 동일한 JSON 필드명을 유지한다. */
@Data
public class FactRefundResponse {
    private Long refundId;
    private String orderId;
    private Long paymentId;
    private BigDecimal amount;
    private String reason;
    private LocalDate refundDate;
    private Long cancelId;
    private Long returnId;
    private String pgCancelTid;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactRefundResponse from(FactRefund entity) {
        FactRefundResponse response = new FactRefundResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
