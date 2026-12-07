package com.themountain.api.dto.order;

import com.themountain.api.entity.FactPayment;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** FactPayment 조회 응답 DTO. 기존 Entity와 동일한 JSON 필드명을 유지한다. */
@Data
public class FactPaymentResponse {
    private Long paymentId;
    private String orderId;
    private String paymentMethod;
    private BigDecimal amount;
    private LocalDateTime paidAt;
    private String status;
    private String pgProvider;
    private String pgTid;
    private String approvalNo;
    private Integer installmentMonths;
    private String failCode;
    private String failMessage;

    // 저장되지 않는 파생 값: 환불 완료 합계와 순 결제액(결제금액 - 환불 합계)
    private BigDecimal refundedAmount;
    private BigDecimal netPaidAmount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactPaymentResponse from(FactPayment entity) {
        FactPaymentResponse response = new FactPaymentResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
