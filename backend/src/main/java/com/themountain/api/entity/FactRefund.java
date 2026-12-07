package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: N. 주문/결제/환불/반품/교환
 * 원본 테이블: fact_refund
 */
@Data
@Entity
@Table(name = "fact_refund")
public class FactRefund {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "refund_id")
    private Long refundId;
    @Column(name = "order_id", nullable = false)
    private String orderId;
    @Column(name = "payment_id", nullable = false)
    private Long paymentId;
    @Column(name = "amount", nullable = false)
    private BigDecimal amount;
    @Column(name = "reason")
    private String reason;
    @Column(name = "refund_date", nullable = false)
    private LocalDate refundDate;
    @Column(name = "cancel_id")
    private Long cancelId;
    @Column(name = "return_id")
    private Long returnId;
    // 실제 PG 연동 전이라 비어 있다. 연동 예정이므로 컬럼 유지
    @Column(name = "pg_cancel_tid")
    private String pgCancelTid;
    @Column(name = "status", nullable = false)
    private String status = "COMPLETED";
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
