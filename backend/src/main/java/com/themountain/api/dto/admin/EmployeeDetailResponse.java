package com.themountain.api.dto.admin;

import com.themountain.api.dto.hr.DimJobResponse;
import com.themountain.api.dto.hr.DimPositionResponse;
import com.themountain.api.dto.hr.FactAttendanceResponse;
import com.themountain.api.dto.hr.FactBenefitResponse;
import com.themountain.api.dto.hr.FactBonusResponse;
import com.themountain.api.dto.hr.FactLeaveResponse;
import com.themountain.api.dto.hr.FactOvertimeResponse;
import com.themountain.api.dto.hr.FactPerformanceEvaluationResponse;
import com.themountain.api.dto.hr.FactRecruitmentResponse;
import com.themountain.api.dto.hr.FactTrainingResponse;
import com.themountain.api.dto.store.FactStoreEmployeeScheduleResponse;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Data
@Builder
public class EmployeeDetailResponse {

    // 직원 기본정보
    private EmployeeInfo employee;

    // 로그인 계정
    private AccountSummary account;

    // 현재 조직 및 직급
    private OrganizationSummary organization;
    private DimPositionResponse position;
    private DimJobResponse job;

    // 인사 발령 및 재직 이력
    private List<EmploymentHistoryInfo> employmentHistory;

    // 직원 기본정보 변경 이력
    private List<ProfileHistoryInfo> profileHistory;

    // 기타 인사 데이터
    private List<FactAttendanceResponse> attendance;
    private List<FactLeaveResponse> leaves;
    private List<FactOvertimeResponse> overtime;
    private List<FactTrainingResponse> training;
    private List<FactBenefitResponse> benefits;
    private List<FactBonusResponse> bonuses;
    private List<FactPerformanceEvaluationResponse> evaluations;
    private List<FactRecruitmentResponse> recruitment;
    private List<FactStoreEmployeeScheduleResponse> storeSchedules;

    @Data
    @Builder
    public static class EmployeeInfo {
        private String employeeId;
        private String name;
        private LocalDate birthDate;
        private String gender;
        private LocalDate joinDate;
        private LocalDate resignDate;
        private String employmentType;
        private Long positionId;
        private Long jobId;
        private LocalTime checkInStandard;
    }

    // 직원 상세정보에 필요한 조직 정보만 반환
    @Data
    @Builder
    public static class OrganizationSummary {
        private String orgName;
        private String orgLevel;
        private String orgType;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Data
    @Builder
    public static class AccountSummary {
        private String accountId;
        private String email;
        private String accountType;
        private String status;
        private String role;
        private LocalDateTime lastLoginAt;
        private LocalDateTime createdAt;
    }

    @Data
    @Builder
    public static class ProfileHistoryInfo {
        private Long historyId;
        private String fieldName;
        private String oldValue;
        private String newValue;
        private String changedBy;
        private String changedByName;
        private LocalDateTime createdAt;
    }

    @Data
    @Builder
    public static class EmploymentHistoryInfo {
        private Long historyId;
        private String employeeId;
        private String eventType;
        private LocalDate eventDate;

        // 이전 조직
        private Long fromOrgId;
        private String fromOrgName;

        // 변경 조직
        private Long toOrgId;
        private String toOrgName;

        // 이전 직급
        private Long fromPositionId;
        private String fromPositionName;

        // 변경 직급
        private Long toPositionId;
        private String toPositionName;

        // 이전 직무
        private Long fromJobId;
        private String fromJobName;

        // 변경 직무
        private Long toJobId;
        private String toJobName;

        // 퇴직 사유
        private String terminationReasonCode;
        private String terminationReasonName;

        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
}
