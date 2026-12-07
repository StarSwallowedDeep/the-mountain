package com.themountain.api.dto.production;
import com.themountain.api.dto.DateRange;

import com.themountain.api.entity.FactProductionDefect;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.dto.DtoEntityMapper;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

/** 등록 요청 DTO. 자동 생성 PK는 요청에서 받지 않으며 기존 API 필드명은 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactProductionDefectRequest {
    @NotBlank(message = "lotId은(는) 필수입니다.")
    @Size(max = 255, message = "lotId은(는) 255자 이하여야 합니다.")
    private String lotId;

    @NotNull(message = "defectQty은(는) 필수입니다.")
    @Positive(message = "defectQty은(는) 1 이상이어야 합니다.")
    private Integer defectQty;

    @NotBlank(message = "defectType은(는) 필수입니다.")
    @Size(max = 255, message = "defectType은(는) 255자 이하여야 합니다.")
    private String defectType;

    @NotNull(message = "defectDate은(는) 필수입니다.")
    @DateRange private LocalDate defectDate;

    public FactProductionDefect toEntity() {
        FactProductionDefect entity = new FactProductionDefect();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
