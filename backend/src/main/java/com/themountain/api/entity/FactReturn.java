package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: N. 주문/결제/환불/반품/교환
 * 원본 테이블: fact_return
 */
@Data
@Entity
@Table(name = "fact_return")
public class FactReturn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "return_id")
    private Long returnId;
    @Column(name = "order_item_seq", nullable = false)
    private Long orderItemSeq;
    @Column(name = "qty", nullable = false)
    private Integer qty;
    @Column(name = "reason")
    private String reason;
    @Column(name = "return_date", nullable = false)
    private LocalDate returnDate;
    @Column(name = "status", nullable = false)
    private String status;  // 접수/수거중/검수대기/완료/불량
    @Column(name = "claim_reason_cd")
    private String claimReasonCd;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
