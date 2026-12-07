package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: R. HR 확장
 * 원본 테이블: fact_leave
 */
@Data
@Entity
@Table(name = "fact_leave")
public class FactLeave {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "leave_id")
    private Long leaveId;
    @Column(name = "employee_id", nullable = false)
    private String employeeId;
    @Column(name = "leave_type", nullable = false)
    private String leaveType;  // 연차/병가/경조사
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;
    @Column(name = "days", nullable = false)
    private BigDecimal days;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
