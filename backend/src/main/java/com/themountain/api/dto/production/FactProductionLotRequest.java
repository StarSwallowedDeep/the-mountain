package com.themountain.api.dto.production;
import com.themountain.api.dto.DateRange;

import com.themountain.api.entity.FactProductionLot;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.dto.DtoEntityMapper;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

/** 등록 요청 DTO. 자동 생성 PK는 요청에서 받지 않으며 기존 API 필드명은 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactProductionLotRequest {
    @NotBlank(message = "prodOrderId은(는) 필수입니다.")
    @Size(max = 255, message = "prodOrderId은(는) 255자 이하여야 합니다.")
    private String prodOrderId;

    @NotNull(message = "lotQty은(는) 필수입니다.")
    @Positive(message = "lotQty은(는) 1 이상이어야 합니다.")
    private Integer lotQty;

    @NotNull(message = "startDate은(는) 필수입니다.")
    @DateRange private LocalDate startDate;

    public FactProductionLot toEntity() {
        FactProductionLot entity = new FactProductionLot();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
