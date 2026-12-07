package com.themountain.api.dto.hr;

import com.themountain.api.entity.FactAttendance;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** FactAttendance 조회 응답 DTO. 기존 API JSON 필드명을 유지한다. */
@Data
public class FactAttendanceResponse {
    private Long attendanceId;
    private String employeeId;
    private String employeeName;
    private LocalDate workDate;
    private LocalDateTime checkIn;
    private LocalDateTime checkOut;
    private String status;
    private LocalTime checkInStandard;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactAttendanceResponse from(FactAttendance entity) {
        FactAttendanceResponse response = new FactAttendanceResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
