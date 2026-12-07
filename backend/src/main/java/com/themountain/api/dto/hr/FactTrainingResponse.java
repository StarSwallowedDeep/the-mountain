package com.themountain.api.dto.hr;

import com.themountain.api.entity.FactTraining;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactTraining 조회 응답 DTO. 기존 API JSON 필드명을 유지한다. */
@Data
public class FactTrainingResponse {
    private Long trainingId;
    private String employeeId;
    private String employeeName;
    private String trainingName;
    private LocalDate trainingDate;
    private BigDecimal hours;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactTrainingResponse from(FactTraining entity) {
        FactTrainingResponse response = new FactTrainingResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
