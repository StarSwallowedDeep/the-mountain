package com.themountain.api.dto.procurement;

import com.themountain.api.entity.FactPurchaseReceipt;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactPurchaseReceipt 조회 응답 DTO. 기존 Entity와 동일한 JSON 필드명을 유지한다. */
@Data
public class FactPurchaseReceiptResponse {
    private Long receiptId;
    private String poId;
    private Long materialId;
    private String materialName;
    private BigDecimal receivedQty;
    private LocalDate receivedDate;
    private String warehouseId;
    private String warehouseName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactPurchaseReceiptResponse from(FactPurchaseReceipt entity) {
        FactPurchaseReceiptResponse response = new FactPurchaseReceiptResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
