package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 도메인: O. 재고/물류 트랜잭션 확장
 * 원본 테이블: fact_logistics_cost
 */
@Data
@Entity
@Table(name = "fact_logistics_cost")
public class FactLogisticsCost {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cost_id")
    private Long costId;
    @Column(name = "`year_month`", nullable = false)
    private String yearMonth;
    @Column(name = "warehouse_id")
    private String warehouseId;
    @Column(name = "cost_type", nullable = false)
    private String costType;  // 보관비/배송비/포장비
    @Column(name = "amount", nullable = false)
    private BigDecimal amount;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
