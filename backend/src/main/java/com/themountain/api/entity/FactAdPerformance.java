package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: Q. 마케팅/CRM 퍼널
 * 원본 테이블: fact_ad_performance
 */
@Data
@Entity
@Table(name = "fact_ad_performance")
public class FactAdPerformance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ad_perf_id")
    private Long adPerfId;
    @Column(name = "campaign_id", nullable = false)
    private Long campaignId;
    @Column(name = "ad_date", nullable = false)
    private LocalDate adDate;
    @Column(name = "impressions", nullable = false)
    private Integer impressions;
    @Column(name = "clicks", nullable = false)
    private Integer clicks;
    @Column(name = "conversions", nullable = false)
    private Integer conversions;
    @Column(name = "spend", nullable = false)
    private BigDecimal spend;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
