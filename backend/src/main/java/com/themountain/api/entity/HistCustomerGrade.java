package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: Q. 마케팅/CRM 퍼널
 * 원본 테이블: hist_customer_grade
 */
@Data
@Entity
@Table(name = "hist_customer_grade")
public class HistCustomerGrade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "grade_hist_id")
    private Long gradeHistId;
    @Column(name = "customer_id", nullable = false)
    private String customerId;
    @Column(name = "from_grade")
    private String fromGrade;
    @Column(name = "to_grade", nullable = false)
    private String toGrade;
    @Column(name = "changed_date", nullable = false)
    private LocalDate changedDate;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
