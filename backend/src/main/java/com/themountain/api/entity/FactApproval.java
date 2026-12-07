package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: I. 전사 공통 / 그룹웨어
 * 원본 테이블: fact_approval (전자결재 문서)
 */
@Data
@Entity
@Table(name = "fact_approval")
public class FactApproval {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "approval_id")
    private Long approvalId;

    @Column(name = "doc_no", nullable = false, unique = true, length = 30)
    private String docNo;  // APR-yyyyMMdd-NNN (서버 발급)

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "requester_id", nullable = false)
    private String requesterId;

    @Column(name = "org_id", nullable = false)
    private Long orgId;

    @Column(name = "approval_type", nullable = false)
    private String approvalType;

    @Column(name = "status", nullable = false)
    private String status;  // 기안/상신/승인/반려/취소

    @Column(name = "requested_date")
    private LocalDateTime requestedDate;  // 상신 일시

    @Column(name = "completed_date")
    private LocalDateTime completedDate;  // 최종 처리 일시

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
