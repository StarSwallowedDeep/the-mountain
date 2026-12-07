package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 도메인: B. 영업기획 / 영업관리
 * 원본 테이블: mart_quota_achievement
 */
@Data
@Entity
@Table(name = "mart_quota_achievement")
public class MartQuotaAchievement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "achievement_id")
    private Long achievementId;
    @Column(name = "`year_month`", nullable = false)
    private String yearMonth;
    @Column(name = "sales_org_id", nullable = false)
    private Long salesOrgId;
    @Column(name = "target_amount", nullable = false)
    private BigDecimal targetAmount;
    @Column(name = "actual_amount", nullable = false)
    private BigDecimal actualAmount;
    @Column(name = "achievement_rate", nullable = false)
    private BigDecimal achievementRate;  // %
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
