package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: A. HR / 인사
 * 원본 테이블: hist_employment
 */
@Data
@Entity
@Table(name = "hist_employment")
public class HistEmployment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "history_id")
    private Long historyId;

    @Column(name = "employee_id", nullable = false)
    private String employeeId;

    @Column(name = "event_type", nullable = false)
    private String eventType;  // 입사/승진/이동/직무변경/퇴직

    @Column(name = "event_date", nullable = false)
    private LocalDate eventDate;

    @Column(name = "from_org_id")
    private Long fromOrgId;

    @Column(name = "to_org_id")
    private Long toOrgId;

    @Column(name = "from_position_id")
    private Long fromPositionId;

    @Column(name = "to_position_id")
    private Long toPositionId;

    @Column(name = "from_job_id")
    private Long fromJobId;

    @Column(name = "to_job_id")
    private Long toJobId;

    @Column(name = "termination_reason_code")
    private String terminationReasonCode;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
