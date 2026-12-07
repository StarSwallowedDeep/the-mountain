package com.themountain.api.dto.order;

import com.themountain.api.entity.FactOrderCancelItem;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** FactOrderCancelItem 조회 응답 DTO. 기존 Entity와 동일한 JSON 필드명을 유지한다. */
@Data
public class FactOrderCancelItemResponse {
    private Long cancelItemId;
    private Long cancelId;
    private Long orderItemSeq;
    private String productName; // orderItemSeq 옆 이름(ResponseNames가 채운다)
    private Integer cancelQty;
    private BigDecimal cancelAmount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactOrderCancelItemResponse from(FactOrderCancelItem entity) {
        FactOrderCancelItemResponse response = new FactOrderCancelItemResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
