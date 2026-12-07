package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 도메인: N. 주문/결제/환불/반품/교환
 * 원본 테이블: fact_discount
 */
@Data
@Entity
@Table(name = "fact_discount")
public class FactDiscount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "discount_id")
    private Long discountId;
    @Column(name = "order_item_seq", nullable = false)
    private Long orderItemSeq;
    @Column(name = "discount_type", nullable = false)
    private String discountType;  // 쿠폰/등급할인/이벤트할인
    @Column(name = "discount_amount", nullable = false)
    private BigDecimal discountAmount;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
