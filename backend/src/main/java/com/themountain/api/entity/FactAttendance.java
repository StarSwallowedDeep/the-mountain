package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 도메인: R. HR 확장
 * 원본 테이블: fact_attendance
 */
@Data
@Entity
@Table(name = "fact_attendance")
public class FactAttendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "attendance_id")
    private Long attendanceId;
    @Column(name = "employee_id", nullable = false)
    private String employeeId;
    @Column(name = "work_date", nullable = false)
    private LocalDate workDate;
    @Column(name = "check_in")
    private LocalDateTime checkIn;
    @Column(name = "check_out")
    private LocalDateTime checkOut;
    @Column(name = "status", nullable = false)
    private String status;  // 정상/지각 (출근 기준 시간 이후 출근이면 지각)
    // 해당 일자에 적용된 출근 기준 시간 (직원 설정이 바뀌어도 당시 기준 보존)
    @Column(name = "check_in_standard")
    private LocalTime checkInStandard;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
