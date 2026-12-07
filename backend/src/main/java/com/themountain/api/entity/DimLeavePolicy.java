package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 도메인: A. HR / 인사
 * 연차 부여 기준. 근속 연수 구간별 연간 부여일수를 관리한다.
 */
@Data
@Entity
@Table(name = "dim_leave_policy")
public class DimLeavePolicy {

    public static final String ACCRUAL_YEARLY = "연 단위";
    public static final String ACCRUAL_MONTHLY = "월 단위";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "policy_id")
    private Long policyId;

    // 근속 N년 이상 (완료한 근속 연수 기준)
    @Column(name = "min_years", nullable = false)
    private Integer minYears;

    // 근속 N년 미만. 비우면 상한 없음.
    @Column(name = "max_years")
    private Integer maxYears;

    // 해당 구간의 연간 부여일수 (월 단위 발생이면 발생 상한)
    @Column(name = "grant_days", nullable = false, precision = 5, scale = 1)
    private BigDecimal grantDays;

    // 연 단위: 기간 시작 시 전체 부여 / 월 단위: 경과 개월 수만큼 발생(상한 grantDays)
    @Column(name = "accrual_type", nullable = false)
    private String accrualType;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}