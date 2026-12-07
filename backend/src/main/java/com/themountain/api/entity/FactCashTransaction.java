package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: S. 재무/회계
 * 원본 테이블: fact_cash_transaction
 */
@Data
@Entity
@Table(name = "fact_cash_transaction")
public class FactCashTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cash_txn_id")
    private Long cashTxnId;
    @Column(name = "txn_date", nullable = false)
    private LocalDate txnDate;
    @Column(name = "txn_type", nullable = false)
    private String txnType;  // 입금/출금
    @Column(name = "account_id", nullable = false)
    private String accountId;
    @Column(name = "org_id", nullable = false)
    private Long orgId;
    @Column(name = "amount", nullable = false)
    private BigDecimal amount;
    @Column(name = "description")
    private String description;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
