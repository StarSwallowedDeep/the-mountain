package com.themountain.api.dto.claim;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class AdminReturnResponse {
    private Long returnId;
    private String orderId;
    private String customerId;
    private String productId;
    private String productName;
    private String color;
    private String size;
    private Integer qty;
    private String reason;
    private String claimReasonCd;
    private String claimReasonName;
    private String status;
    private LocalDate returnDate;
    private LocalDateTime createdAt;
    private BigDecimal refundAmount;
}
