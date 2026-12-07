package com.themountain.api.dto.finance;
import com.themountain.api.dto.DateRange;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactAccountsPayable;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/** FactAccountsPayable 등록·수정 요청. 기존 Entity의 JSON 필드명과 타입 및 기본값을 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactAccountsPayableRequest {
    @NotNull(message = "supplierId은(는) 필수입니다.")
    private Long supplierId;
    @NotBlank(message = "invoiceId은(는) 필수입니다.")
    private String invoiceId;
    @NotNull(message = "amount은(는) 필수입니다.")
    @Positive(message = "매입채무 금액은 0보다 커야 합니다.")
    private BigDecimal amount;
    @NotNull(message = "dueDate은(는) 필수입니다.")
    @DateRange(maxFutureDays = 1825) private LocalDate dueDate;
    public FactAccountsPayable toEntity() {
        FactAccountsPayable entity = new FactAccountsPayable();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
