package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 도메인: N. 주문/결제/환불/반품/교환
 * 원본 테이블: fact_payment
 */
@Data
@Entity
@Table(name = "fact_payment")
public class FactPayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_id")
    private Long paymentId;
    @Column(name = "order_id", nullable = false)
    private String orderId;
    @Column(name = "payment_method", nullable = false)
    private String paymentMethod;  // 카드/간편결제/무통장
    @Column(name = "amount", nullable = false)
    private BigDecimal amount;
    @Column(name = "paid_at", nullable = false)
    private LocalDateTime paidAt;
    @Column(name = "status", nullable = false)
    private String status;  // 완료/실패/취소
    // 실제 PG 연동 전이라 비어 있다. 연동 예정이므로 컬럼 유지
    @Column(name = "pg_provider")
    private String pgProvider;
    @Column(name = "pg_tid")
    private String pgTid;
    @Column(name = "approval_no")
    private String approvalNo;
    @Column(name = "installment_months", nullable = false)
    private Integer installmentMonths = 0;
    @Column(name = "fail_code")
    private String failCode;
    @Column(name = "fail_message")
    private String failMessage;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
