package com.themountain.api.dto.order;

import com.themountain.api.entity.FactSalesOrderItem;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** FactSalesOrderItem 조회 응답 DTO. 기존 Entity와 동일한 JSON 필드명을 유지한다. */
@Data
public class FactSalesOrderItemResponse {
    private Long orderItemSeq;
    private String orderId;
    private String productId;
    private String productName;
    private String color;
    private String size;
    private Integer qty;
    private BigDecimal unitPrice;
    private BigDecimal amount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactSalesOrderItemResponse from(FactSalesOrderItem entity) {
        FactSalesOrderItemResponse response = new FactSalesOrderItemResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
