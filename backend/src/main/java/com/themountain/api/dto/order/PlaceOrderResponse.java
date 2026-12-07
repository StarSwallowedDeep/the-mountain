package com.themountain.api.dto.order;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class PlaceOrderResponse {

    private String orderId;
    private String status;
    private BigDecimal netAmount;
    private String message;
    private Boolean isGuest;  // 비회원 주문 여부
}
