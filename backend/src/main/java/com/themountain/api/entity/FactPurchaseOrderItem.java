package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 도메인: K. 구매/발주
 * 원본 테이블: fact_purchase_order_item
 */
@Data
@Entity
@Table(name = "fact_purchase_order_item")
public class FactPurchaseOrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "po_item_id")
    private Long poItemId;
    @Column(name = "po_id", nullable = false)
    private String poId;
    @Column(name = "material_id", nullable = false)
    private Long materialId;
    @Column(name = "qty", nullable = false)
    private BigDecimal qty;
    @Column(name = "unit_price", nullable = false)
    private BigDecimal unitPrice;
    @Column(name = "amount", nullable = false)
    private BigDecimal amount;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
