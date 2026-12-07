package com.themountain.api.dto.hr;

import com.themountain.api.entity.HistEmployment;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** HistEmployment 조회 응답 DTO. 기존 API JSON 필드명을 유지한다. */
@Data
public class HistEmploymentResponse {
    private Long historyId;
    private String employeeId;
    private String eventType;
    private LocalDate eventDate;
    private Long fromOrgId;
    private Long toOrgId;
    private Long fromPositionId;
    private Long toPositionId;
    private Long fromJobId;
    private Long toJobId;
    private String terminationReasonCode;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static HistEmploymentResponse from(HistEmployment entity) {
        HistEmploymentResponse response = new HistEmploymentResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
