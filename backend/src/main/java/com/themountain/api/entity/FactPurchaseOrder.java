package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: K. 구매/발주
 * 원본 테이블: fact_purchase_order
 */
@Data
@Entity
@Table(name = "fact_purchase_order")
public class FactPurchaseOrder {

    @Id
    @Column(name = "po_id")
    private String poId;
    @Column(name = "supplier_id", nullable = false)
    private Long supplierId;
    @Column(name = "order_date", nullable = false)
    private LocalDate orderDate;
    @Column(name = "expected_date")
    private LocalDate expectedDate;
    @Column(name = "status", nullable = false)
    private String status;  // 발주/확정/입고완료/취소
    @Column(name = "total_amount", nullable = false)
    private BigDecimal totalAmount;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
