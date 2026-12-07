package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: R. HR 확장
 * 원본 테이블: fact_performance_evaluation
 */
@Data
@Entity
@Table(name = "fact_performance_evaluation")
public class FactPerformanceEvaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "eval_id")
    private Long evalId;
    @Column(name = "employee_id", nullable = false)
    private String employeeId;
    @Column(name = "eval_year", nullable = false)
    private Integer evalYear;
    @Column(name = "eval_grade", nullable = false)
    private String evalGrade;  // S/A/B/C/D
    @Column(name = "evaluator_employee_id")
    private String evaluatorEmployeeId;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
