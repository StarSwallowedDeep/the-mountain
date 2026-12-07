package com.themountain.api.dto.finance;
import com.themountain.api.dto.DateRange;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactExpense;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/** FactExpense 등록·수정 요청. 기존 Entity의 JSON 필드명과 타입 및 기본값을 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactExpenseRequest {
    // 조직(orgId)은 입력받지 않고 서비스가 비용센터의 조직으로 채운다.
    @NotBlank(message = "costCenterId은(는) 필수입니다.")
    private String costCenterId;
    @NotBlank(message = "accountId은(는) 필수입니다.")
    private String accountId;
    @NotNull(message = "expenseDate은(는) 필수입니다.")
    @DateRange private LocalDate expenseDate;
    @NotNull(message = "amount은(는) 필수입니다.")
    @jakarta.validation.constraints.PositiveOrZero(message = "amount은(는) 0 이상이어야 합니다.")
    private BigDecimal amount;
    private String description;
    public FactExpense toEntity() {
        FactExpense entity = new FactExpense();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
