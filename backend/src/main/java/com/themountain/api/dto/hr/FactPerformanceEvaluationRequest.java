package com.themountain.api.dto.hr;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.entity.FactPerformanceEvaluation;
import com.themountain.api.dto.DtoEntityMapper;
import jakarta.validation.constraints.*;
import lombok.Data;

/** FactPerformanceEvaluation 등록 요청 DTO. PK는 서버/DB가 관리하고 기존 필드명을 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactPerformanceEvaluationRequest {
    @NotBlank(message = "employeeId은(는) 필수입니다.")
    private String employeeId;

    @NotNull(message = "evalYear은(는) 필수입니다.")
    private Integer evalYear;

    @NotBlank(message = "evalGrade은(는) 필수입니다.")
    private String evalGrade;

    @NotBlank(message = "평가자는 필수입니다.")
    private String evaluatorEmployeeId;

    public FactPerformanceEvaluation toEntity() {
        FactPerformanceEvaluation entity = new FactPerformanceEvaluation();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
