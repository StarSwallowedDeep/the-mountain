package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 도메인: S. 재무/회계
 * 원본 테이블: fact_depreciation
 */
@Data
@Entity
@Table(name = "fact_depreciation")
public class FactDepreciation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "depreciation_id")
    private Long depreciationId;
    @Column(name = "asset_id", nullable = false, length = 20)
    private String assetId;
    @Column(name = "`year_month`", nullable = false)
    private String yearMonth;
    @Column(name = "depreciation_amount", nullable = false)
    private BigDecimal depreciationAmount;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
