package com.themountain.api.dto.finance;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactBudget;
import lombok.Data;
import java.math.BigDecimal;

/** FactBudget 등록·수정 요청. 기존 Entity의 JSON 필드명과 타입 및 기본값을 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactBudgetRequest {
    @NotNull(message = "fiscalYear은(는) 필수입니다.")
    private Integer fiscalYear;
    @NotNull(message = "orgId은(는) 필수입니다.")
    private Long orgId;
    @NotBlank(message = "accountId은(는) 필수입니다.")
    private String accountId;
    @NotNull(message = "budgetAmount은(는) 필수입니다.")
    @jakarta.validation.constraints.PositiveOrZero(message = "budgetAmount은(는) 0 이상이어야 합니다.")
    private BigDecimal budgetAmount;
    public FactBudget toEntity() {
        FactBudget entity = new FactBudget();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
