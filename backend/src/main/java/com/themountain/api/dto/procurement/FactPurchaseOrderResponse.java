package com.themountain.api.dto.procurement;

import com.themountain.api.entity.FactPurchaseOrder;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactPurchaseOrder 조회 응답 DTO. 기존 Entity와 동일한 JSON 필드명을 유지한다. */
@Data
public class FactPurchaseOrderResponse {
    private String poId;
    private Long supplierId;
    private String supplierName;
    private LocalDate orderDate;
    private LocalDate expectedDate;
    private String status;
    private BigDecimal totalAmount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactPurchaseOrderResponse from(FactPurchaseOrder entity) {
        FactPurchaseOrderResponse response = new FactPurchaseOrderResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
