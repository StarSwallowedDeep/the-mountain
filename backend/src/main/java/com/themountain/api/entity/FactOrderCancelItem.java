package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 도메인: N. 주문/결제/환불/반품/교환 (7단계 확장: 부분취소)
 * 원본 테이블: fact_order_cancel_item
 */
@Data
@Entity
@Table(name = "fact_order_cancel_item")
public class FactOrderCancelItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cancel_item_id")
    private Long cancelItemId;
    @Column(name = "cancel_id", nullable = false)
    private Long cancelId;
    @Column(name = "order_item_seq", nullable = false)
    private Long orderItemSeq;
    @Column(name = "cancel_qty", nullable = false)
    private Integer cancelQty;
    @Column(name = "cancel_amount", nullable = false)
    private BigDecimal cancelAmount;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
