package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: L. 생산 프로세스 확장
 * 원본 테이블: fact_production_lot
 */
@Data
@Entity
@Table(name = "fact_production_lot")
public class FactProductionLot {

    @Id
    @Column(name = "lot_id")
    private String lotId;
    @Column(name = "prod_order_id", nullable = false)
    private String prodOrderId;
    @Column(name = "lot_qty", nullable = false)
    private Integer lotQty;
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;
    @Column(name = "end_date")
    private LocalDate endDate;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
