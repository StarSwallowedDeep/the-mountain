package com.themountain.api.dto.inventory;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactStockAdjustment;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactStockAdjustment 조회 응답 DTO. */
@Data
public class FactStockAdjustmentResponse {
    private Long adjustmentId;
    private String productId;
    private String productName;
    private String productColor;
    private String productSize;
    private String warehouseId;
    private String warehouseName;
    private Long storeId;
    private String storeName;
    private Integer systemQty;
    private Integer countedQty;
    private Integer diffQty;
    private LocalDate adjustDate;
    private String reason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactStockAdjustmentResponse from(FactStockAdjustment entity) {
        FactStockAdjustmentResponse response = new FactStockAdjustmentResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
