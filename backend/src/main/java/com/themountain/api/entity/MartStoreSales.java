package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: P. 매장 운영
 * 원본 테이블: mart_store_sales
 */
@Data
@Entity
@Table(name = "mart_store_sales")
public class MartStoreSales {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "store_sales_id")
    private Long storeSalesId;
    @Column(name = "store_id", nullable = false)
    private Long storeId;
    @Column(name = "sale_date", nullable = false)
    private LocalDate saleDate;
    @Column(name = "sales_amount", nullable = false)
    private BigDecimal salesAmount;
    @Column(name = "transaction_count", nullable = false)
    private Integer transactionCount;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
