package com.themountain.api.dto.hr;
import com.themountain.api.dto.DateRange;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.entity.FactTraining;
import com.themountain.api.dto.DtoEntityMapper;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/** FactTraining 등록 요청 DTO. PK는 서버/DB가 관리하고 기존 필드명을 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactTrainingRequest {
    @NotBlank(message = "employeeId은(는) 필수입니다.")
    private String employeeId;

    @NotBlank(message = "trainingName은(는) 필수입니다.")
    private String trainingName;

    @NotNull(message = "trainingDate은(는) 필수입니다.")
    @DateRange private LocalDate trainingDate;

    @NotNull(message = "교육시간은 필수입니다.")
    @Positive(message = "교육시간은 0보다 커야 합니다.")
    private BigDecimal hours;

    public FactTraining toEntity() {
        FactTraining entity = new FactTraining();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
