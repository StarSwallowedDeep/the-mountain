package com.themountain.api.dto.inventory;

import com.themountain.api.entity.FactStockIn;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactStockIn 조회 응답 DTO. 기존 Entity와 동일한 JSON 필드명을 유지한다. */
@Data
public class FactStockInResponse {
    private Long stockInId;
    private String productId;
    private String productName;
    private String productColor;
    private String productSize;
    private String warehouseId;
    private String warehouseName;
    private Integer qty;
    private String sourceType;
    private LocalDate stockInDate;
    private String prodOrderId;
    private Long returnId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactStockInResponse from(FactStockIn entity) {
        FactStockInResponse response = new FactStockInResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
