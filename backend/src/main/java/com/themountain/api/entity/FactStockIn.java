package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: O. 재고/물류 트랜잭션 확장
 * 원본 테이블: fact_stock_in
 */
@Data
@Entity
@Table(name = "fact_stock_in")
public class FactStockIn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "stock_in_id")
    private Long stockInId;
    @Column(name = "product_id", nullable = false)
    private String productId;
    @Column(name = "warehouse_id", nullable = false)
    private String warehouseId;
    @Column(name = "qty", nullable = false)
    private Integer qty;
    @Column(name = "source_type", nullable = false)
    private String sourceType;  // 생산입고/구매입고/반품입고/교환회수입고
    @Column(name = "stock_in_date", nullable = false)
    private LocalDate stockInDate;
    @Column(name = "prod_order_id")
    private String prodOrderId;
    @Column(name = "return_id")
    private Long returnId;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
