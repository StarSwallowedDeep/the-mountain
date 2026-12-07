package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: S. 재무/회계
 * 원본 테이블: fact_accounts_payable
 */
@Data
@Entity
@Table(name = "fact_accounts_payable")
public class FactAccountsPayable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ap_id")
    private Long apId;
    @Column(name = "supplier_id", nullable = false)
    private Long supplierId;
    @Column(name = "invoice_id", nullable = false)
    private String invoiceId;
    @Column(name = "amount", nullable = false)
    private BigDecimal amount;
    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;
    @Column(name = "status", nullable = false)
    private String status;  // 미지급/지급완료
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
