package com.themountain.api.dto.hr;

import com.themountain.api.entity.HistSalary;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** HistSalary 조회 응답 DTO. 기존 API JSON 필드명을 유지한다. */
@Data
public class HistSalaryResponse {
    private Long salaryId;
    private String employeeId;
    private String employeeName;
    private LocalDate effectiveDate;
    private BigDecimal annualSalary;
    private String salaryType;
    private BigDecimal increaseRate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static HistSalaryResponse from(HistSalary entity) {
        HistSalaryResponse response = new HistSalaryResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
