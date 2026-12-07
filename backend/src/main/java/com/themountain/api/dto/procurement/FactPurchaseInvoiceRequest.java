package com.themountain.api.dto.procurement;
import com.themountain.api.dto.DateRange;

import com.themountain.api.entity.FactPurchaseInvoice;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.dto.DtoEntityMapper;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/** 등록 요청 DTO. 자동 생성 PK는 요청에서 받지 않으며 기존 API 필드명은 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactPurchaseInvoiceRequest {
    @NotBlank(message = "supplierInvoiceNo은(는) 필수입니다.")
    @Size(max = 100, message = "supplierInvoiceNo은(는) 100자 이하여야 합니다.")
    private String supplierInvoiceNo;

    @NotBlank(message = "poId은(는) 필수입니다.")
    @Size(max = 255, message = "poId은(는) 255자 이하여야 합니다.")
    private String poId;

    @NotNull(message = "supplierId은(는) 필수입니다.")
    private Long supplierId;

    @NotNull(message = "invoiceDate은(는) 필수입니다.")
    @DateRange private LocalDate invoiceDate;

    @NotNull(message = "amount은(는) 필수입니다.")
    @Positive(message = "인보이스 금액은 0보다 커야 합니다.")
    private BigDecimal amount;

    public FactPurchaseInvoice toEntity() {
        FactPurchaseInvoice entity = new FactPurchaseInvoice();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
