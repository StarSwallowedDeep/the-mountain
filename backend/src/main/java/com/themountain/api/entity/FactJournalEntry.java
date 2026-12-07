package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 도메인: S. 재무/회계
 * 원본 테이블: fact_journal_entry
 */
@Data
@Entity
@Table(name = "fact_journal_entry")
public class FactJournalEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "entry_id")
    private Long entryId;
    @Column(name = "journal_id", nullable = false)
    private String journalId;
    @Column(name = "account_id", nullable = false)
    private String accountId;
    @Column(name = "debit_amount", nullable = false)
    private BigDecimal debitAmount;
    @Column(name = "credit_amount", nullable = false)
    private BigDecimal creditAmount;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
