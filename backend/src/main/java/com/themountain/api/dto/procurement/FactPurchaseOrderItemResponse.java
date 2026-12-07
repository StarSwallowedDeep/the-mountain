package com.themountain.api.dto.procurement;

import com.themountain.api.entity.FactPurchaseOrderItem;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** FactPurchaseOrderItem 조회 응답 DTO. 기존 Entity와 동일한 JSON 필드명을 유지한다. */
@Data
public class FactPurchaseOrderItemResponse {
    private Long poItemId;
    private String poId;
    private Long materialId;
    private String materialName;
    private BigDecimal qty;
    private BigDecimal unitPrice;
    private BigDecimal amount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactPurchaseOrderItemResponse from(FactPurchaseOrderItem entity) {
        FactPurchaseOrderItemResponse response = new FactPurchaseOrderItemResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
