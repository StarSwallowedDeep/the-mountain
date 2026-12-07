package com.themountain.api.dto.finance;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/** 매출채권 회수 등록 요청. 이번에 회수한 금액(누적이 아님). */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactAccountsReceivableCollectRequest {
    @NotNull(message = "amount은(는) 필수입니다.")
    private BigDecimal amount;
}
