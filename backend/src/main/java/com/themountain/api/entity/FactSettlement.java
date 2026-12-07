package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 도메인: F. 채널 / 판매 / 정산
 * 원본 테이블: fact_settlement
 */
@Data
@Entity
@Table(name = "fact_settlement")
public class FactSettlement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "settlement_id")
    private Long settlementId;
    @Column(name = "channel_id", nullable = false)
    private String channelId;
    @Column(name = "`year_month`", nullable = false)
    private String yearMonth;
    @Column(name = "gross_sales", nullable = false)
    private BigDecimal grossSales;
    @Column(name = "commission_amount", nullable = false)
    private BigDecimal commissionAmount;
    @Column(name = "net_settlement", nullable = false)
    private BigDecimal netSettlement;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
