package com.themountain.api.dto.hr;

import com.themountain.api.entity.FactLeave;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactLeave 조회 응답 DTO. 기존 API JSON 필드명을 유지한다. */
@Data
public class FactLeaveResponse {
    private Long leaveId;
    private String employeeId;
    private String employeeName;
    private String leaveType;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal days;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactLeaveResponse from(FactLeave entity) {
        FactLeaveResponse response = new FactLeaveResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
