package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: K. 구매/발주
 * 원본 테이블: fact_purchase_receipt
 */
@Data
@Entity
@Table(name = "fact_purchase_receipt")
public class FactPurchaseReceipt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "receipt_id")
    private Long receiptId;
    @Column(name = "po_id", nullable = false)
    private String poId;
    @Column(name = "material_id", nullable = false)
    private Long materialId;
    @Column(name = "received_qty", nullable = false)
    private BigDecimal receivedQty;
    @Column(name = "received_date", nullable = false)
    private LocalDate receivedDate;
    @Column(name = "warehouse_id", nullable = false)
    private String warehouseId;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
