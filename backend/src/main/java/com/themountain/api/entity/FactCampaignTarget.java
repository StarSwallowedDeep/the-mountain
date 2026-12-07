package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: Q. 마케팅/CRM 퍼널
 * 원본 테이블: fact_campaign_target
 */
@Data
@Entity
@Table(name = "fact_campaign_target")
public class FactCampaignTarget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "target_id")
    private Long targetId;
    @Column(name = "campaign_id", nullable = false)
    private Long campaignId;
    @Column(name = "customer_id", nullable = false)
    private String customerId;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
