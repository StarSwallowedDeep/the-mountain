package com.themountain.api.dto.hr;

import com.themountain.api.entity.FactOvertime;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactOvertime 조회 응답 DTO. 기존 API JSON 필드명을 유지한다. */
@Data
public class FactOvertimeResponse {
    private Long overtimeId;
    private String employeeId;
    private String employeeName;
    private LocalDate workDate;
    private BigDecimal hours;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactOvertimeResponse from(FactOvertime entity) {
        FactOvertimeResponse response = new FactOvertimeResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
