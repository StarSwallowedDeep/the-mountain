package com.themountain.api.dto.procurement;

import com.themountain.api.entity.FactSupplierPayment;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactSupplierPayment 조회 응답 DTO. 기존 Entity와 동일한 JSON 필드명을 유지한다. */
@Data
public class FactSupplierPaymentResponse {
    private Long paymentId;
    private String invoiceId;
    private Long supplierId;
    private String supplierName;
    private LocalDate paymentDate;
    private BigDecimal amount;
    private String paymentMethod;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactSupplierPaymentResponse from(FactSupplierPayment entity) {
        FactSupplierPaymentResponse response = new FactSupplierPaymentResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
