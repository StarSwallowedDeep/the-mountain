package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: Q. 마케팅/CRM 퍼널
 * 원본 테이블: fact_campaign_response
 */
@Data
@Entity
@Table(name = "fact_campaign_response")
public class FactCampaignResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "response_id")
    private Long responseId;
    @Column(name = "campaign_id", nullable = false)
    private Long campaignId;
    @Column(name = "customer_id", nullable = false)
    private String customerId;
    @Column(name = "response_type", nullable = false)
    private String responseType;  // 열람/클릭/구매전환
    @Column(name = "response_date", nullable = false)
    private LocalDateTime responseDate;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
