package com.themountain.api.dto.order;

import com.themountain.api.entity.FactDiscount;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** FactDiscount 조회 응답 DTO. 기존 Entity와 동일한 JSON 필드명을 유지한다. */
@Data
public class FactDiscountResponse {
    private Long discountId;
    private Long orderItemSeq;
    private String productName; // orderItemSeq 옆 이름(ResponseNames가 채운다)
    private String discountType;
    private BigDecimal discountAmount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactDiscountResponse from(FactDiscount entity) {
        FactDiscountResponse response = new FactDiscountResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
