package com.themountain.api.dto.procurement;
import com.themountain.api.dto.DateRange;

import com.themountain.api.entity.FactSupplierPayment;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.dto.DtoEntityMapper;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/** 등록 요청 DTO. 자동 생성 PK는 요청에서 받지 않으며 기존 API 필드명은 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactSupplierPaymentRequest {
    @NotBlank(message = "invoiceId은(는) 필수입니다.")
    @Size(max = 255, message = "invoiceId은(는) 255자 이하여야 합니다.")
    private String invoiceId;

    @NotNull(message = "supplierId은(는) 필수입니다.")
    private Long supplierId;

    @NotNull(message = "paymentDate은(는) 필수입니다.")
    @DateRange private LocalDate paymentDate;

    @NotNull(message = "amount은(는) 필수입니다.")
    @Positive(message = "지급 금액은 0보다 커야 합니다.")
    private BigDecimal amount;

    @NotBlank(message = "paymentMethod은(는) 필수입니다.")
    @Size(max = 255, message = "paymentMethod은(는) 255자 이하여야 합니다.")
    private String paymentMethod;

    public FactSupplierPayment toEntity() {
        FactSupplierPayment entity = new FactSupplierPayment();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
