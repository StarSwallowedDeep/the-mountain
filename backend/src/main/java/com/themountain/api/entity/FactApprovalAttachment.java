package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: I. 전사 공통 / 그룹웨어
 * 원본 테이블: fact_approval_attachment (결재 문서 첨부파일, /uploads/approvals/ 저장)
 */
@Data
@Entity
@Table(name = "fact_approval_attachment")
public class FactApprovalAttachment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "attach_id")
    private Long attachId;

    @Column(name = "approval_id", nullable = false)
    private Long approvalId;

    @Column(name = "original_name", nullable = false)
    private String originalName;  // 표시용 (정제된 원본 파일명)

    @Column(name = "stored_name", nullable = false, length = 100)
    private String storedName;  // UUID + 확장자 (서버 생성)

    @Column(name = "file_size", nullable = false)
    private Long fileSize;

    @Column(name = "content_type", length = 100)
    private String contentType;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
