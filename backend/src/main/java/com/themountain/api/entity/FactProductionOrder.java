package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: L. 생산 프로세스 확장
 * 원본 테이블: fact_production_order
 */
@Data
@Entity
@Table(name = "fact_production_order")
public class FactProductionOrder {

    @Id
    @Column(name = "prod_order_id")
    private String prodOrderId;
    @Column(name = "product_id", nullable = false)
    private String productId;
    @Column(name = "factory_id", nullable = false)
    private Long factoryId;
    @Column(name = "order_qty", nullable = false)
    private Integer orderQty;
    @Column(name = "order_date", nullable = false)
    private LocalDate orderDate;
    @Column(name = "due_date")
    private LocalDate dueDate;
    @Column(name = "status", nullable = false)
    private String status;  // 지시/진행중/완료/취소
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
