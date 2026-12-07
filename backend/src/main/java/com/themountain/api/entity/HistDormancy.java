package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: H. 고객·CRM (고객 휴면 전환/복귀 이력)
 * 원본 테이블: hist_dormancy
 */
@Data
@Entity
@Table(name = "hist_dormancy")
public class HistDormancy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "dormancy_id")
    private Long dormancyId;
    @Column(name = "customer_id", nullable = false)
    private String customerId;
    @Column(name = "event_type", nullable = false)
    private String eventType;  // DORMANT / ACTIVE
    @Column(name = "event_dt", nullable = false)
    private LocalDateTime eventDt;
    @Column(name = "reason_cd")
    private String reasonCd;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
