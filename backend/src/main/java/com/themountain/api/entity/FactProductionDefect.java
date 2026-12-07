package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: L. 생산 프로세스 확장
 * 원본 테이블: fact_production_defect
 */
@Data
@Entity
@Table(name = "fact_production_defect")
public class FactProductionDefect {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "defect_id")
    private Long defectId;
    @Column(name = "lot_id", nullable = false)
    private String lotId;
    @Column(name = "defect_qty", nullable = false)
    private Integer defectQty;
    @Column(name = "defect_type", nullable = false)
    private String defectType;  // 봉제불량/원단불량/오염 등
    @Column(name = "defect_date", nullable = false)
    private LocalDate defectDate;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
