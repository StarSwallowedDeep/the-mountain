package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: S. 재무/회계
 * 원본 테이블: dim_account
 */
@Data
@Entity
@Table(name = "dim_account")
public class DimAccount {

    @Id
    @Column(name = "account_id")
    private String accountId;
    @Column(name = "account_name", nullable = false)
    private String accountName;
    @Column(name = "account_type", nullable = false)
    private String accountType;  // 자산/부채/자본/수익/비용
    @Column(name = "account_category", length = 20)
    private String accountCategory; // 비용 세부 분류: COGS/LABOR/MKT/GEN (선택 사항)
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
