package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: S. 재무/회계
 * 원본 테이블: fact_journal
 */
@Data
@Entity
@Table(name = "fact_journal")
public class FactJournal {

    @Id
    @Column(name = "journal_id")
    private String journalId;
    @Column(name = "journal_date", nullable = false)
    private LocalDate journalDate;
    @Column(name = "description", nullable = false)
    private String description;
    @Column(name = "cost_center_id", length = 20)
    private String costCenterId;
    // '작성중' | '확정'. 서버가 관리한다(확정 API에서만 바뀜).
    @Column(name = "status", nullable = false, length = 10)
    private String status = "작성중";
    @Column(name = "confirmed_at")
    private LocalDateTime confirmedAt;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
