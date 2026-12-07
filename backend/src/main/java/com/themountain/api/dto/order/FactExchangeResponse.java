package com.themountain.api.dto.order;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactExchange;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactExchange 조회 응답. 기존 Entity의 JSON 필드명과 타입을 유지한다. */
@Data
public class FactExchangeResponse {
    private Long exchangeId;
    private Long orderItemSeq;
    private String sourceProductId;
    private String newProductId;
    private String newColor;
    private String newSize;
    private Integer qty;
    private String reason;
    private LocalDate exchangeDate;
    private String claimReasonCd;
    private String claimReasonName;
    private String status;
    private String inspectionCondition;
    private String deliveryId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactExchangeResponse from(FactExchange entity) {
        FactExchangeResponse response = new FactExchangeResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
