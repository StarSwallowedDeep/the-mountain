package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: K. 구매/발주
 * 원본 테이블: fact_purchase_invoice
 */
@Data
@Entity
@Table(name = "fact_purchase_invoice")
public class FactPurchaseInvoice {

    @Id
    @Column(name = "invoice_id")
    private String invoiceId;
    // 내부 PK는 PINV-날짜-순번으로 서버 발급한다.
    // 공급업체가 발행한 원본 번호는 별도 필드에 보존한다.
    @Column(name = "supplier_invoice_no", nullable = false, length = 100)
    private String supplierInvoiceNo;
    @Column(name = "po_id", nullable = false)
    private String poId;
    @Column(name = "supplier_id", nullable = false)
    private Long supplierId;
    @Column(name = "invoice_date", nullable = false)
    private LocalDate invoiceDate;
    @Column(name = "amount", nullable = false)
    private BigDecimal amount;
    @Column(name = "payment_status", nullable = false)
    private String paymentStatus;  // 미지급/지급완료
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
