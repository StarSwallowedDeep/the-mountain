package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 도메인: Q. 마케팅/CRM 퍼널
 * 원본 테이블: fact_marketing_cost
 */
@Data
@Entity
@Table(name = "fact_marketing_cost")
public class FactMarketingCost {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cost_id")
    private Long costId;
    @Column(name = "`year_month`", nullable = false)
    private String yearMonth;
    @Column(name = "campaign_id", nullable = false)
    private Long campaignId;
    @Column(name = "cost_type", nullable = false)
    private String costType;  // 광고비/제작비/인플루언서비
    @Column(name = "amount", nullable = false)
    private BigDecimal amount;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
