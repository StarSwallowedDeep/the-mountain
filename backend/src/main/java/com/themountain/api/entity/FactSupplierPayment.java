package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: K. 구매/발주
 * 원본 테이블: fact_supplier_payment
 */
@Data
@Entity
@Table(name = "fact_supplier_payment")
public class FactSupplierPayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_id")
    private Long paymentId;
    @Column(name = "invoice_id", nullable = false)
    private String invoiceId;
    @Column(name = "supplier_id", nullable = false)
    private Long supplierId;
    @Column(name = "payment_date", nullable = false)
    private LocalDate paymentDate;
    @Column(name = "amount", nullable = false)
    private BigDecimal amount;
    @Column(name = "payment_method", nullable = false)
    private String paymentMethod;  // 계좌이체/어음
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
