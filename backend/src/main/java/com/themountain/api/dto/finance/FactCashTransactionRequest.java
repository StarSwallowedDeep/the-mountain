package com.themountain.api.dto.finance;
import com.themountain.api.dto.DateRange;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactCashTransaction;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/** FactCashTransaction 등록·수정 요청. 기존 Entity의 JSON 필드명과 타입 및 기본값을 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactCashTransactionRequest {
    @NotNull(message = "txnDate은(는) 필수입니다.")
    @DateRange private LocalDate txnDate;
    @NotBlank(message = "txnType은(는) 필수입니다.")
    private String txnType;
    @NotBlank(message = "accountId은(는) 필수입니다.")
    private String accountId;
    @NotNull(message = "orgId은(는) 필수입니다.")
    private Long orgId;
    @NotNull(message = "amount은(는) 필수입니다.")
    @jakarta.validation.constraints.PositiveOrZero(message = "amount은(는) 0 이상이어야 합니다.")
    private BigDecimal amount;
    private String description;
    public FactCashTransaction toEntity() {
        FactCashTransaction entity = new FactCashTransaction();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
