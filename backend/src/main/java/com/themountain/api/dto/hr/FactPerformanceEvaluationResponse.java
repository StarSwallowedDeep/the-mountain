package com.themountain.api.dto.hr;

import com.themountain.api.entity.FactPerformanceEvaluation;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.LocalDateTime;

/** FactPerformanceEvaluation 조회 응답 DTO. 기존 API JSON 필드명을 유지한다. */
@Data
public class FactPerformanceEvaluationResponse {
    private Long evalId;
    private String employeeId;
    private String employeeName;
    private Integer evalYear;
    private String evalGrade;
    private String evaluatorEmployeeId;
    private String evaluatorEmployeeName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactPerformanceEvaluationResponse from(FactPerformanceEvaluation entity) {
        FactPerformanceEvaluationResponse response = new FactPerformanceEvaluationResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
