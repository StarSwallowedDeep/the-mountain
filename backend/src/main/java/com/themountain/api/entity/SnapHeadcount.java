package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: A. HR / 인사
 * 원본 테이블: snap_headcount
 */
@Data
@Entity
@Table(name = "snap_headcount")
public class SnapHeadcount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "snapshot_id")
    private Long snapshotId;

    @Column(name = "snapshot_date", nullable = false)
    private LocalDate snapshotDate;

    @Column(name = "org_id", nullable = false)
    private Long orgId;

    @Column(name = "position_id", nullable = false)
    private Long positionId;

    @Column(name = "job_id", nullable = false)
    private Long jobId;

    @Column(name = "headcount", nullable = false)
    private Integer headcount;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
