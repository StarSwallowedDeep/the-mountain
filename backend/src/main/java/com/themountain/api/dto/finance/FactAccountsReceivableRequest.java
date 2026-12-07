package com.themountain.api.dto.finance;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import com.themountain.api.dto.ValidationPatterns;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactAccountsReceivable;
import lombok.Data;
import java.math.BigDecimal;

/** FactAccountsReceivable 등록·수정 요청. 기존 Entity의 JSON 필드명과 타입 및 기본값을 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactAccountsReceivableRequest {
    @NotBlank(message = "channelId은(는) 필수입니다.")
    private String channelId;
    @NotBlank(message = "yearMonth은(는) 필수입니다.")
    @Pattern(regexp = ValidationPatterns.YEAR_MONTH, message = "연월은 YYYY-MM 형식이어야 합니다.")
    private String yearMonth;
    @NotNull(message = "amount은(는) 필수입니다.")
    @Positive(message = "amount은(는) 0보다 커야 합니다.")
    private BigDecimal amount;
    public FactAccountsReceivable toEntity() {
        FactAccountsReceivable entity = new FactAccountsReceivable();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
