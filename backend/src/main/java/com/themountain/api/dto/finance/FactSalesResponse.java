package com.themountain.api.dto.finance;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactSales;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactSales 조회 응답. 기존 Entity의 JSON 필드명과 타입을 유지한다. */
@Data
public class FactSalesResponse {
    private Long orderItemId;
    private String productId;
    private String productName;
    private String productColor;
    private String productSize;
    private String channelId;
    private String channelName;
    private Long storeId;
    private String storeName;
    private String customerId;
    private LocalDate saleDate;
    private Integer qty;
    private BigDecimal salesAmount;
    private BigDecimal discountAmount;
    private BigDecimal couponAmount;
    private BigDecimal costAmount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long sourceOrderItemSeq;
    private Long sourceReturnId;

    public static FactSalesResponse from(FactSales entity) {
        FactSalesResponse response = new FactSalesResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
