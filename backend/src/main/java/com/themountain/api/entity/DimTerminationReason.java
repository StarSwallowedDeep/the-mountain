package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: A. HR / 인사
 * 원본 테이블: dim_termination_reason
 */
@Data
@Entity
@Table(name = "dim_termination_reason")
public class DimTerminationReason {

    @Id
    @Column(name = "reason_code")
    private String reasonCode;
    @Column(name = "reason_name", nullable = false)
    private String reasonName;  // 이직/권고사직/계약만료/정년 등
    @Column(name = "category", nullable = false)
    private String category;  // 자발/비자발
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
