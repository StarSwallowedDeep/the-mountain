package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: A. HR / 인사
 * 원본 테이블: hist_salary
 */
@Data
@Entity
@Table(name = "hist_salary")
public class HistSalary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "salary_id")
    private Long salaryId;
    @Column(name = "employee_id", nullable = false)
    private String employeeId;
    @Column(name = "effective_date", nullable = false)
    private LocalDate effectiveDate;
    @Column(name = "annual_salary", nullable = false)
    private BigDecimal annualSalary;
    @Column(name = "salary_type", nullable = false)
    private String salaryType;  // 기본급/인센티브
    @Column(name = "increase_rate")
    private BigDecimal increaseRate;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
