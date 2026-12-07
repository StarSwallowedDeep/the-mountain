package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: M. 상품마스터 세분화 + 가격이력
 * 원본 테이블: dim_season
 */
@Data
@Entity
@Table(name = "dim_season")
public class DimSeason {

    @Id
    @Column(name = "season_id")
    private String seasonId;
    @Column(name = "season_name", nullable = false)
    private String seasonName;  // 25SS/25FW 등
    @Column(name = "year", nullable = false)
    private Integer year;
    @Column(name = "half", nullable = false)
    private String half;  // SS/FW
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
