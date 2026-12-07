package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 재고 실사 보정. 실물을 센 수량(실사)과 전산 재고의 차이를 기록하고,
 * 그 차이만큼 재고 원장에 '조정' 거래를 남긴다. 수정·삭제 없이 새 보정으로 정정한다.
 */
@Data
@Entity
@Table(name = "fact_stock_adjustment")
public class FactStockAdjustment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "adjustment_id")
    private Long adjustmentId;
    @Column(name = "product_id", nullable = false)
    private String productId;
    @Column(name = "warehouse_id")
    private String warehouseId;   // 창고 재고를 보정할 때(매장 ID와 둘 중 하나)
    @Column(name = "store_id")
    private Long storeId;         // 매장 재고를 보정할 때
    @Column(name = "system_qty", nullable = false)
    private Integer systemQty;   // 보정 직전 전산 재고(정상 재고)
    @Column(name = "counted_qty", nullable = false)
    private Integer countedQty;  // 실물을 센 수량
    @Column(name = "diff_qty", nullable = false)
    private Integer diffQty;     // 실사 - 전산 (음수면 재고 감소)
    @Column(name = "adjust_date", nullable = false)
    private LocalDate adjustDate;
    @Column(name = "reason", nullable = false)
    private String reason;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
