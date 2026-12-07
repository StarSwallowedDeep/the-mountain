package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: R. HR 확장
 * 원본 테이블: fact_bonus
 */
@Data
@Entity
@Table(name = "fact_bonus")
public class FactBonus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "bonus_id")
    private Long bonusId;
    @Column(name = "employee_id", nullable = false)
    private String employeeId;
    @Column(name = "bonus_type", nullable = false)
    private String bonusType;  // 성과급/명절상여/특별상여
    @Column(name = "amount", nullable = false)
    private BigDecimal amount;
    @Column(name = "paid_date", nullable = false)
    private LocalDate paidDate;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
