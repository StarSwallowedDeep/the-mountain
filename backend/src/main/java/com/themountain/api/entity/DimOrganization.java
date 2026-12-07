package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: A. HR / 인사
 * 원본 테이블: dim_organization
 */
@Data
@Entity
@Table(name = "dim_organization")
public class DimOrganization {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "org_id")
    private Long orgId;

    @Column(name = "org_name", nullable = false)
    private String orgName;

    @Column(name = "parent_org_id")
    private Long parentOrgId;

    @Column(name = "org_level", nullable = false)
    private String orgLevel;  // 본부/팀

    @Column(name = "org_type")
    private String orgType;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
