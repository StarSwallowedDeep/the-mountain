package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 도메인: B. 영업기획 / 영업관리
 * 원본 테이블: fact_sales_plan
 */
@Data
@Entity
@Table(name = "fact_sales_plan")
public class FactSalesPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "plan_id")
    private Long planId;
    @Column(name = "fiscal_year", nullable = false)
    private Integer fiscalYear;
    @Column(name = "month", nullable = false)
    private Integer month;
    @Column(name = "channel_id", nullable = false)
    private String channelId;
    @Column(name = "sales_org_id", nullable = false)
    private Long salesOrgId;
    @Column(name = "target_amount", nullable = false)
    private BigDecimal targetAmount;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
