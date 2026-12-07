package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: R. HR 확장
 * 원본 테이블: fact_overtime
 */
@Data
@Entity
@Table(name = "fact_overtime")
public class FactOvertime {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "overtime_id")
    private Long overtimeId;
    @Column(name = "employee_id", nullable = false)
    private String employeeId;
    @Column(name = "work_date", nullable = false)
    private LocalDate workDate;
    @Column(name = "hours", nullable = false)
    private BigDecimal hours;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
