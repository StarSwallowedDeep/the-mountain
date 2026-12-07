package com.themountain.api.dto.inventory;

import com.themountain.api.entity.FactStockOut;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactStockOut 조회 응답 DTO. 기존 Entity와 동일한 JSON 필드명을 유지한다. */
@Data
public class FactStockOutResponse {
    private Long stockOutId;
    private String productId;
    private String productName;
    private String productColor;
    private String productSize;
    private String warehouseId;
    private String warehouseName;
    private Integer qty;
    private String destType;
    private LocalDate stockOutDate;
    private String orderId;
    private String channelId;
    private String channelName;
    private Long storeId;
    private String storeName;
    private String reason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactStockOutResponse from(FactStockOut entity) {
        FactStockOutResponse response = new FactStockOutResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
