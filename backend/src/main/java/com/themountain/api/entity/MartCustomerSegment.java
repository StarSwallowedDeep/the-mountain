package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: G. 고객 / CRM / CS
 * 원본 테이블: mart_customer_segment
 */
@Data
@Entity
@Table(name = "mart_customer_segment")
public class MartCustomerSegment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "segment_id")
    private Long segmentId;
    @Column(name = "customer_id", nullable = false)
    private String customerId;
    @Column(name = "rfm_segment", nullable = false)
    private String rfmSegment;
    @Column(name = "last_purchase_date")
    private LocalDate lastPurchaseDate;
    @Column(name = "purchase_frequency", nullable = false)
    private Integer purchaseFrequency;
    @Column(name = "avg_order_value")
    private BigDecimal avgOrderValue;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
