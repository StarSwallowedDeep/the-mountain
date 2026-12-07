package com.themountain.api.dto.store;

import com.themountain.api.entity.FactStoreEmployeeSchedule;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.*;

/** FactStoreEmployeeSchedule 조회 응답 DTO. 기존 API JSON 필드명과 타입을 유지한다. */
@Data
public class FactStoreEmployeeScheduleResponse {
    private Long scheduleId;
    private Long storeId;
    private String storeName;
    private String employeeId;
    private String employeeName;
    private LocalDate workDate;
    private String shift;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactStoreEmployeeScheduleResponse from(FactStoreEmployeeSchedule entity) {
        FactStoreEmployeeScheduleResponse response = new FactStoreEmployeeScheduleResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
