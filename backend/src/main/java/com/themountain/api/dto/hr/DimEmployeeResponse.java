package com.themountain.api.dto.hr;

import com.themountain.api.entity.DimEmployee;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** DimEmployee 조회 응답 DTO. 기존 API JSON 필드명을 유지한다. */
@Data
public class DimEmployeeResponse {
    private String employeeId;
    private String name;
    private LocalDate birthDate;
    private String gender;
    private LocalDate joinDate;
    private LocalDate resignDate;
    private Long positionId;
    private String positionName;
    private Long jobId;
    private String jobName;
    private Long orgId;
    private String orgName;
    private String employmentType;
    private LocalTime checkInStandard;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DimEmployeeResponse from(DimEmployee entity) {
        DimEmployeeResponse response = new DimEmployeeResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
