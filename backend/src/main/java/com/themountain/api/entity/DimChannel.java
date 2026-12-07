package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 도메인: F. 채널 / 판매 / 정산
 * 원본 테이블: dim_channel
 */
@Data
@Entity
@Table(name = "dim_channel")
public class DimChannel {

    @Id
    @Column(name = "channel_id")
    private String channelId;
    @Column(name = "channel_name", nullable = false)
    private String channelName;
    @Column(name = "channel_type", nullable = false)
    private String channelType;  // 자사몰/편집샵/백화점/아울렛/로드샵
    @Column(name = "commission_rate")
    private BigDecimal commissionRate;  // 수수료율(%)
    @Column(name = "sales_org_id")
    private Long salesOrgId;  // 담당 영업조직 → dim_sales_org
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
