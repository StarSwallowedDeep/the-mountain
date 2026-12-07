package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: I. 전사 공통 / 그룹웨어
 * 원본 테이블: fact_approval_line (결재선: 문서당 1~5단계)
 */
@Data
@Entity
@Table(name = "fact_approval_line",
        uniqueConstraints = @UniqueConstraint(name = "uk_approval_line_step", columnNames = {"approval_id", "step_no"}))
public class FactApprovalLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "line_id")
    private Long lineId;

    @Column(name = "approval_id", nullable = false)
    private Long approvalId;

    @Column(name = "step_no", nullable = false)
    private Integer stepNo;  // 1부터

    @Column(name = "approver_id", nullable = false)
    private String approverId;

    @Column(name = "status", nullable = false, length = 10)
    private String status = "대기";  // 대기/승인/반려

    @Column(name = "acted_at")
    private LocalDateTime actedAt;

    @Column(name = "line_comment", columnDefinition = "TEXT")
    private String comment;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
