package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: S. 재무/회계
 * 원본 테이블: dim_fixed_asset
 */
@Data
@Entity
@Table(name = "dim_fixed_asset")
public class DimFixedAsset {

    @Id
    @Column(name = "asset_id", length = 20)
    private String assetId; // 업무 코드이자 PK(FA001), 서버 자동 채번

    @Column(name = "asset_name", nullable = false)
    private String assetName;

    @Column(name = "asset_category", nullable = false, length = 30)
    private String assetCategory; // 건물/기계장치/차량운반구/비품/기타

    @Column(name = "org_id", nullable = false)
    private Long orgId;

    @Column(name = "acquisition_date", nullable = false)
    private LocalDate acquisitionDate;

    @Column(name = "acquisition_cost", nullable = false)
    private BigDecimal acquisitionCost;

    @Column(name = "useful_life_years", nullable = false)
    private Integer usefulLifeYears;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
