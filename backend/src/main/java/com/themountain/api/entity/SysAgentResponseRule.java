package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: J. AI Agent / RBAC
 * 원본 테이블: sys_agent_response_rule
 */
@Data
@Entity
@Table(name = "sys_agent_response_rule")
public class SysAgentResponseRule {

    @Id
    @Column(name = "rule_id")
    private String ruleId;
    @Column(name = "question_pattern", nullable = false)
    private String questionPattern;
    @Column(name = "verified_sql", nullable = false, columnDefinition = "TEXT")
    private String verifiedSql;
    @Column(name = "category")
    private String category;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
