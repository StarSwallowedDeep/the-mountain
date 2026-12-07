package com.themountain.api.dto.inventory;

import com.themountain.api.entity.FactLogisticsCost;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.dto.DtoEntityMapper;
import jakarta.validation.constraints.*;
import com.themountain.api.dto.ValidationPatterns;
import lombok.Data;
import java.math.BigDecimal;

/** 등록 요청 DTO. 자동 생성 PK는 요청에서 받지 않으며 기존 API 필드명은 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactLogisticsCostRequest {
    @NotBlank(message = "yearMonth은(는) 필수입니다.")
    @Pattern(regexp = ValidationPatterns.YEAR_MONTH, message = "연월은 YYYY-MM 형식이어야 합니다.")
    @Size(max = 255, message = "yearMonth은(는) 255자 이하여야 합니다.")
    private String yearMonth;

    @NotBlank(message = "warehouseId은(는) 필수입니다.")
    @Size(max = 255, message = "warehouseId은(는) 255자 이하여야 합니다.")
    private String warehouseId;

    @NotBlank(message = "costType은(는) 필수입니다.")
    @Size(max = 255, message = "costType은(는) 255자 이하여야 합니다.")
    private String costType;

    @NotNull(message = "amount은(는) 필수입니다.")
    @PositiveOrZero(message = "비용 금액은 0 이상이어야 합니다.")
    private BigDecimal amount;

    public FactLogisticsCost toEntity() {
        FactLogisticsCost entity = new FactLogisticsCost();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
