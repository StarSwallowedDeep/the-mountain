package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: P. 매장 운영
 * 원본 테이블: fact_store_daily
 */
@Data
@Entity
@Table(name = "fact_store_daily")
public class FactStoreDaily {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "daily_id")
    private Long dailyId;
    @Column(name = "store_id", nullable = false)
    private Long storeId;
    @Column(name = "report_date", nullable = false)
    private LocalDate reportDate;
    @Column(name = "open_time", nullable = false, length = 5)
    private String openTime;
    @Column(name = "close_time", nullable = false, length = 5)
    private String closeTime;
    @Column(name = "staff_count", nullable = false)
    private Integer staffCount;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
