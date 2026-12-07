package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: N. 주문/결제/환불/반품/교환 (7단계 확장: 상태이력)
 * 원본 테이블: hist_order_status
 */
@Data
@Entity
@Table(name = "hist_order_status")
public class HistOrderStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "hist_id")
    private Long histId;
    @Column(name = "order_id", nullable = false)
    private String orderId;
    @Column(name = "from_status")
    private String fromStatus;
    @Column(name = "to_status", nullable = false)
    private String toStatus;
    @Column(name = "changed_at", nullable = false)
    private LocalDateTime changedAt;
    @Column(name = "changed_by_type", nullable = false)
    private String changedByType = "SYSTEM";
    @Column(name = "changed_by_id")
    private String changedById;
    @Column(name = "memo")
    private String memo;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
