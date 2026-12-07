package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: Q. 마케팅/CRM 퍼널
 * 원본 테이블: fact_product_view
 */
@Data
@Entity
@Table(name = "fact_product_view")
public class FactProductView {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "view_id")
    private Long viewId;
    @Column(name = "session_id", nullable = false)
    private String sessionId;
    @Column(name = "customer_id")
    private String customerId;
    @Column(name = "product_id", nullable = false)
    private String productId;
    @Column(name = "viewed_at", nullable = false)
    private LocalDateTime viewedAt;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
