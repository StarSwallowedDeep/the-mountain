package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: O. 재고/물류 (7단계 확장: 배송 예외)
 * 원본 테이블: fact_delivery_exception
 */
@Data
@Entity
@Table(name = "fact_delivery_exception")
public class FactDeliveryException {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "exception_id")
    private Long exceptionId;
    @Column(name = "delivery_id", nullable = false)
    private String deliveryId;
    @Column(name = "exception_type", nullable = false)
    private String exceptionType;
    @Column(name = "claim_reason_cd")
    private String claimReasonCd;
    @Column(name = "attempt_no", nullable = false)
    private Integer attemptNo = 1;
    @Column(name = "occurred_at", nullable = false)
    private LocalDateTime occurredAt;
    @Column(name = "resolution")
    private String resolution;
    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;
    @Column(name = "memo")
    private String memo;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
