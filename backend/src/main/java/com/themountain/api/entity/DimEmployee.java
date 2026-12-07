package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 도메인: A. HR / 인사
 * 원본 테이블: dim_employee
 */
@Data
@Entity
@Table(name = "dim_employee")
public class DimEmployee {

    @Id
    @Column(name = "employee_id")
    private String employeeId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(name = "gender", length = 10)
    private String gender;

    @Column(name = "join_date", nullable = false)
    private LocalDate joinDate;

    @Column(name = "resign_date")
    private LocalDate resignDate;

    @Column(name = "position_id", nullable = false)
    private Long positionId;

    @Column(name = "job_id", nullable = false)
    private Long jobId;

    @Column(name = "org_id", nullable = false)
    private Long orgId;

    @Column(name = "employment_type", nullable = false)
    private String employmentType;

    @Column(name = "check_in_standard")
    private LocalTime checkInStandard;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
