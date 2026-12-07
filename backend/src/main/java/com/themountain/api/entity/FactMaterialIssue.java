package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: L. 생산 프로세스 확장
 * 원본 테이블: fact_material_issue
 */
@Data
@Entity
@Table(name = "fact_material_issue")
public class FactMaterialIssue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "issue_id")
    private Long issueId;
    @Column(name = "lot_id", nullable = false)
    private String lotId;
    @Column(name = "material_id", nullable = false)
    private Long materialId;

    @Column(name = "warehouse_id", nullable = false)
    private String warehouseId;
    @Column(name = "issued_qty", nullable = false)
    private BigDecimal issuedQty;
    @Column(name = "issue_date", nullable = false)
    private LocalDate issueDate;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
