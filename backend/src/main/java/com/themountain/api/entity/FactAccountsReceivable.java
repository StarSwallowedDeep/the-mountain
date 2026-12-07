package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: S. 재무/회계
 * 원본 테이블: fact_accounts_receivable
 */
@Data
@Entity
@Table(name = "fact_accounts_receivable")
public class FactAccountsReceivable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ar_id")
    private Long arId;
    @Column(name = "channel_id", nullable = false)
    private String channelId;
    @Column(name = "`year_month`", nullable = false)
    private String yearMonth;
    @Column(name = "amount", nullable = false)
    private BigDecimal amount;
    @Column(name = "collected_amount", nullable = false)
    private BigDecimal collectedAmount;
    @Column(name = "status", nullable = false)
    private String status;  // 미수/회수완료
    @Column(name = "collected_date")
    private LocalDate collectedDate;  // 회수완료가 된 날(다 회수하기 전에는 비어 있음)
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
