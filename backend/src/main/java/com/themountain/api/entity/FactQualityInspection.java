package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: L. 생산 프로세스 확장
 * 원본 테이블: fact_quality_inspection
 */
@Data
@Entity
@Table(name = "fact_quality_inspection")
public class FactQualityInspection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "inspection_id")
    private Long inspectionId;
    @Column(name = "lot_id", nullable = false)
    private String lotId;
    @Column(name = "inspected_qty", nullable = false)
    private Integer inspectedQty;
    @Column(name = "passed_qty", nullable = false)
    private Integer passedQty;
    @Column(name = "inspection_date", nullable = false)
    private LocalDate inspectionDate;
    @Column(name = "inspector_employee_id", nullable = false)
    private String inspectorEmployeeId;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
