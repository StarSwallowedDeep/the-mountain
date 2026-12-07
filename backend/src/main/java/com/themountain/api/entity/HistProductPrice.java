package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: M. 상품마스터 세분화 + 가격이력
 * 원본 테이블: hist_product_price
 */
@Data
@Entity
@Table(name = "hist_product_price")
public class HistProductPrice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "price_hist_id")
    private Long priceHistId;
    @Column(name = "product_id", nullable = false)
    private String productId;
    @Column(name = "policy_id", nullable = false)
    private Long policyId;
    @Column(name = "price", nullable = false)
    private BigDecimal price;
    @Column(name = "effective_from", nullable = false)
    private LocalDate effectiveFrom;
    @Column(name = "effective_to")
    private LocalDate effectiveTo;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
