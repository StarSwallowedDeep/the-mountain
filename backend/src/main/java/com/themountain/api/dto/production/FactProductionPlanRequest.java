package com.themountain.api.dto.production;
import com.themountain.api.dto.DateRange;

import com.themountain.api.entity.FactProductionPlan;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.dto.DtoEntityMapper;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

/** 등록 요청 DTO. 자동 생성 PK는 요청에서 받지 않으며 기존 API 필드명은 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactProductionPlanRequest {
    @NotBlank(message = "productId은(는) 필수입니다.")
    @Size(max = 255, message = "productId은(는) 255자 이하여야 합니다.")
    private String productId;

    @NotNull(message = "factoryId은(는) 필수입니다.")
    private Long factoryId;

    @NotNull(message = "plannedQty은(는) 필수입니다.")
    @Positive(message = "plannedQty은(는) 1 이상이어야 합니다.")
    private Integer plannedQty;

    @NotNull(message = "planDate은(는) 필수입니다.")
    @DateRange(maxFutureDays = 1825) private LocalDate planDate;

    public FactProductionPlan toEntity() {
        FactProductionPlan entity = new FactProductionPlan();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
