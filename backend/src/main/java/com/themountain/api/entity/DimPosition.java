package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: A. HR / 인사
 * 원본 테이블: dim_position
 */
@Data
@Entity
@Table(name = "dim_position")
public class DimPosition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "position_id")
    private Long positionId;

    @Column(name = "position_name", nullable = false)
    private String positionName;

    @Column(name = "position_level", nullable = false)
    private Integer positionLevel;  // 숫자가 클수록 상위 직급

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
