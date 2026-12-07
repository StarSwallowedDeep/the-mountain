package com.themountain.api.dto.admin;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class EmploymentHistoryResponse {

    // 인사 이력 기본 정보
    private Long historyId;

    private String employeeId;
    private String employeeName;

    private String eventType;
    private LocalDate eventDate;

    // 변경 전 조직
    private Long fromOrgId;
    private String fromOrgName;

    // 변경 후 조직
    private Long toOrgId;
    private String toOrgName;

    // 변경 전 직급
    private Long fromPositionId;
    private String fromPositionName;

    // 변경 후 직급
    private Long toPositionId;
    private String toPositionName;

    // 변경 전 직무
    private Long fromJobId;
    private String fromJobName;

    // 변경 후 직무
    private Long toJobId;
    private String toJobName;

    // 퇴직 사유
    private String terminationReasonCode;

    // 생성 및 수정 일시
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
