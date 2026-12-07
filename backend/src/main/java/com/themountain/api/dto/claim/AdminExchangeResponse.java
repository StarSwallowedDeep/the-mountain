package com.themountain.api.dto.claim;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class AdminExchangeResponse {
    private Long exchangeId;
    private String orderId;
    private String customerId;
    private Long orderItemSeq;
    private String sourceProductId;
    private String sourceProductName;
    private String sourceColor;
    private String sourceSize;
    private String newProductId;
    private String targetProductName;
    private String targetColor;
    private String targetSize;
    private Integer qty;
    private String reason;
    private String claimReasonCd;
    private String claimReasonName;
    private String status;
    private String inspectionCondition;
    private LocalDate exchangeDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
