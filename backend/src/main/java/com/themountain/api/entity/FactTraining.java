package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: R. HR 확장
 * 원본 테이블: fact_training
 */
@Data
@Entity
@Table(name = "fact_training")
public class FactTraining {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "training_id")
    private Long trainingId;
    @Column(name = "employee_id", nullable = false)
    private String employeeId;
    @Column(name = "training_name", nullable = false)
    private String trainingName;
    @Column(name = "training_date", nullable = false)
    private LocalDate trainingDate;
    @Column(name = "hours")
    private BigDecimal hours;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
