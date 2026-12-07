package com.themountain.api.dto.hr;

import com.themountain.api.entity.FactRecruitment;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactRecruitment 조회 응답 DTO. 기존 API JSON 필드명을 유지한다. */
@Data
public class FactRecruitmentResponse {
    private Long recruitmentId;
    private String employeeId;
    private String employeeName;
    private String recruitChannelId;
    private String recruitChannelName;
    private LocalDate applyDate;
    private LocalDate hireDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactRecruitmentResponse from(FactRecruitment entity) {
        FactRecruitmentResponse response = new FactRecruitmentResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
