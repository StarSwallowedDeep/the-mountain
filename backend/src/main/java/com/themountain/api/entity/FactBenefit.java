package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: R. HR 확장
 * 원본 테이블: fact_benefit
 */
@Data
@Entity
@Table(name = "fact_benefit")
public class FactBenefit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "benefit_id")
    private Long benefitId;
    @Column(name = "employee_id", nullable = false)
    private String employeeId;
    @Column(name = "benefit_type", nullable = false)
    private String benefitType;  // 건강검진/자기계발비/경조사비
    @Column(name = "amount")
    private BigDecimal amount;
    @Column(name = "used_date", nullable = false)
    private LocalDate usedDate;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
