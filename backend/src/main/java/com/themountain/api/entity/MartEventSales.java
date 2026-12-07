package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 도메인: C. 이벤트 / 프로모션 기획
 * 원본 테이블: mart_event_sales
 */
@Data
@Entity
@Table(name = "mart_event_sales")
public class MartEventSales {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "event_sales_id")
    private Long eventSalesId;
    @Column(name = "event_id", nullable = false)
    private Long eventId;
    @Column(name = "product_id", nullable = false)
    private String productId;
    @Column(name = "channel_id", nullable = false)
    private String channelId;
    @Column(name = "sales_amount", nullable = false)
    private BigDecimal salesAmount;
    @Column(name = "sales_qty", nullable = false)
    private Integer salesQty;
    @Column(name = "vs_normal_uplift")
    private BigDecimal vsNormalUplift;  // 평시 대비 증감률(%)
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
