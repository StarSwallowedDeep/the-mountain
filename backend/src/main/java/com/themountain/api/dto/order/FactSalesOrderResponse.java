package com.themountain.api.dto.order;

import com.themountain.api.entity.FactSalesOrder;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** FactSalesOrder 조회 응답 DTO. 기존 Entity와 동일한 JSON 필드명을 유지한다. */
@Data
public class FactSalesOrderResponse {
    private String orderId;
    private String customerId;
    private String channelId;
    private String channelName;
    private LocalDateTime orderDate;
    private String status;
    private BigDecimal totalAmount;
    private BigDecimal couponAmount;
    private BigDecimal pointAmount;
    private BigDecimal netAmount;
    private BigDecimal shippingFee;
    private String shippingName;
    private String shippingPhone;
    private String shippingAddress;
    private String paymentMethod;
    private String guestEmail;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactSalesOrderResponse from(FactSalesOrder entity) {
        FactSalesOrderResponse response = new FactSalesOrderResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
