package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 도메인: N. 그룹웨어
 * 원본 테이블: fact_schedule
 */
@Data
@Entity
@Table(name = "fact_schedule")
public class FactSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "schedule_id")
    private Long scheduleId;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "schedule_type", nullable = false, length = 50)
    private String scheduleType; // 회의/출장/휴가/기타

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "start_time")
    private LocalTime startTime;  // 선택(회의 등 시간이 있을 때만)

    @Column(name = "end_time")
    private LocalTime endTime;

    @Column(name = "employee_id", nullable = false, length = 50)
    private String employeeId;

    @Column(name = "org_id", nullable = false)
    private Long orgId;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
