package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: J. AI Agent / RBAC
 * 원본 테이블: sys_agent_query_log
 */
@Data
@Entity
@Table(name = "sys_agent_query_log")
public class SysAgentQueryLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "query_id")
    private Long queryId;
    @Column(name = "employee_id", nullable = false)
    private String employeeId;
    @Column(name = "query_text", nullable = false, columnDefinition = "TEXT")
    private String queryText;
    @Column(name = "response_text", columnDefinition = "TEXT")
    private String responseText;
    @Column(name = "query_date", nullable = false)
    private LocalDateTime queryDate;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
