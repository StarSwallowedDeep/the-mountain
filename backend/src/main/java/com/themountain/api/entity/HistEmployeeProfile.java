package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: A. HR / 인사
 * 원본 테이블: hist_employee_profile
 * 직원 기본정보(이름·생년월일·성별·이메일·역할·출근 기준 시간) 변경 이력.
 * 조직·직급·직무 변경은 hist_employment에 기록한다.
 */
@Data
@Entity
@Table(name = "hist_employee_profile")
public class HistEmployeeProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "history_id")
    private Long historyId;

    @Column(name = "employee_id", nullable = false)
    private String employeeId;

    // name / birthDate / gender / email / role / checkInStandard
    @Column(name = "field_name", nullable = false, length = 50)
    private String fieldName;

    @Column(name = "old_value", length = 255)
    private String oldValue;

    @Column(name = "new_value", length = 255)
    private String newValue;

    // 변경을 수행한 관리자의 직원 ID
    @Column(name = "changed_by", nullable = false)
    private String changedBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
