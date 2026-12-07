package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 도메인: P. 매장 운영
 * 원본 테이블: fact_store_expense
 */
@Data
@Entity
@Table(name = "fact_store_expense")
public class FactStoreExpense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "expense_id")
    private Long expenseId;
    @Column(name = "store_id", nullable = false)
    private Long storeId;
    @Column(name = "`year_month`", nullable = false)
    private String yearMonth;
    @Column(name = "expense_type", nullable = false)
    private String expenseType;  // 임대료/인건비/관리비
    @Column(name = "amount", nullable = false)
    private BigDecimal amount;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
