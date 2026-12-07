package com.themountain.api.dto.order;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class OrderSummaryResponse {

    private String orderId;
    private LocalDateTime orderDate;
    private String status;
    private BigDecimal totalAmount;
    private BigDecimal shippingFee;
    private BigDecimal couponAmount;
    private BigDecimal pointAmount;
    private BigDecimal netAmount;

    // 환불 완료 합계와 환불을 뺀 최종 결제금액(netAmount는 주문 당시 금액 그대로)
    private BigDecimal refundedAmount;
    private BigDecimal finalAmount;
    private String shippingName;
    private String shippingPhone;
    private String shippingAddress;
    private String paymentMethod;
    private List<OrderItemDto> items;

    // 주문 품목에 접수된 반품·교환(화면이 진행 현황을 보여 줄 때 쓴다)
    private List<FactReturnResponse> returns;
    private List<FactExchangeResponse> exchanges;
}
