package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: A. HR / 인사
 * 원본 테이블: fact_recruitment
 */
@Data
@Entity
@Table(name = "fact_recruitment")
public class FactRecruitment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "recruitment_id")
    private Long recruitmentId;
    @Column(name = "employee_id", nullable = false)
    private String employeeId;
    @Column(name = "recruit_channel_id", nullable = false)
    private String recruitChannelId;
    @Column(name = "apply_date", nullable = false)
    private LocalDate applyDate;
    @Column(name = "hire_date", nullable = false)
    private LocalDate hireDate;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
