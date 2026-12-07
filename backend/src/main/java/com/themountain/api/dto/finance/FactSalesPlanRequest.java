package com.themountain.api.dto.finance;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactSalesPlan;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;
import java.math.BigDecimal;

/** FactSalesPlan 등록·수정 요청. 기존 Entity의 JSON 필드명과 타입 및 기본값을 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactSalesPlanRequest {
    @NotNull(message = "fiscalYear은(는) 필수입니다.")
    @Min(value = 2000, message = "회계 연도는 2000 이상이어야 합니다.")
    private Integer fiscalYear;
    @NotNull(message = "month은(는) 필수입니다.")
    @Min(value = 1, message = "월은 1 이상이어야 합니다.")
    @Max(value = 12, message = "월은 12 이하여야 합니다.")
    private Integer month;
    @NotBlank(message = "channelId은(는) 필수입니다.")
    private String channelId;
    @NotNull(message = "salesOrgId은(는) 필수입니다.")
    private Long salesOrgId;
    @NotNull(message = "targetAmount은(는) 필수입니다.")
    @PositiveOrZero(message = "목표 금액은 0 이상이어야 합니다.")
    private BigDecimal targetAmount;
    public FactSalesPlan toEntity() {
        FactSalesPlan entity = new FactSalesPlan();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
