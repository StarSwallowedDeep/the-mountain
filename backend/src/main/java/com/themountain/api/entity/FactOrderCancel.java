package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 도메인: N. 주문/결제/환불/반품/교환 (7단계 확장: 취소)
 * 원본 테이블: fact_order_cancel
 */
@Data
@Entity
@Table(name = "fact_order_cancel")
public class FactOrderCancel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cancel_id")
    private Long cancelId;
    @Column(name = "order_id", nullable = false)
    private String orderId;
    @Column(name = "cancel_type", nullable = false)
    private String cancelType;
    @Column(name = "claim_reason_cd", nullable = false)
    private String claimReasonCd;
    @Column(name = "reason_detail")
    private String reasonDetail;
    @Column(name = "requested_by_type", nullable = false)
    private String requestedByType;
    @Column(name = "requested_by_id")
    private String requestedById;
    @Column(name = "requested_at", nullable = false)
    private LocalDateTime requestedAt;
    @Column(name = "status", nullable = false)
    private String status = "REQUESTED";
    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;
    @Column(name = "cancel_amount", nullable = false)
    private BigDecimal cancelAmount = BigDecimal.ZERO;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
