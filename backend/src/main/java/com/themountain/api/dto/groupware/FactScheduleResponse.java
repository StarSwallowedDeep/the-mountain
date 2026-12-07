package com.themountain.api.dto.groupware;

import com.themountain.api.entity.FactSchedule;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.*;

/** FactSchedule 조회 응답 DTO. 기존 API JSON 필드명과 타입을 유지한다. */
@Data
public class FactScheduleResponse {
    private Long scheduleId;
    private String title;
    private String scheduleType;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String employeeId;
    private String employeeName;
    private Long orgId;
    private String orgName;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactScheduleResponse from(FactSchedule entity) {
        FactScheduleResponse response = new FactScheduleResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
