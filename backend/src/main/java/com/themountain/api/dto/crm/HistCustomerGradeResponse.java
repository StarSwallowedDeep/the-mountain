package com.themountain.api.dto.crm;

import com.themountain.api.entity.HistCustomerGrade;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** HistCustomerGrade 조회 응답 DTO. 기존 API JSON 필드명을 유지한다. */
@Data
public class HistCustomerGradeResponse {
    private Long gradeHistId;
    private String customerId;
    private String fromGrade;
    private String toGrade;
    private LocalDate changedDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static HistCustomerGradeResponse from(HistCustomerGrade entity) {
        HistCustomerGradeResponse response = new HistCustomerGradeResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
