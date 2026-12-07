package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 도메인: P. 매장 운영
 * 원본 테이블: fact_store_target
 */
@Data
@Entity
@Table(name = "fact_store_target")
public class FactStoreTarget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "target_id")
    private Long targetId;
    @Column(name = "store_id", nullable = false)
    private Long storeId;
    @Column(name = "`year_month`", nullable = false)
    private String yearMonth;
    @Column(name = "target_amount", nullable = false)
    private BigDecimal targetAmount;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
