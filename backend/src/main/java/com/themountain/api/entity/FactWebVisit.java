package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: Q. 마케팅/CRM 퍼널
 * 원본 테이블: fact_web_visit
 */
@Data
@Entity
@Table(name = "fact_web_visit")
public class FactWebVisit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "visit_id")
    private Long visitId;
    @Column(name = "customer_id")
    private String customerId;  // 비로그인 방문은 NULL
    @Column(name = "session_id", nullable = false)
    private String sessionId;
    @Column(name = "visit_date", nullable = false)
    private LocalDateTime visitDate;
    @Column(name = "channel_id")
    private String channelId;
    @Column(name = "utm_source")
    private String utmSource;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
