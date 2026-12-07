package com.themountain.api.dto.procurement;

import com.themountain.api.entity.FactPurchaseInvoice;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactPurchaseInvoice 조회 응답 DTO. 기존 Entity와 동일한 JSON 필드명을 유지한다. */
@Data
public class FactPurchaseInvoiceResponse {
    private String invoiceId;
    private String supplierInvoiceNo;
    private String poId;
    private Long supplierId;
    private String supplierName;
    private LocalDate invoiceDate;
    private BigDecimal amount;
    private String paymentStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactPurchaseInvoiceResponse from(FactPurchaseInvoice entity) {
        FactPurchaseInvoiceResponse response = new FactPurchaseInvoiceResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
