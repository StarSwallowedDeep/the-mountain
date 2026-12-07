package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: Q. 마케팅/CRM 퍼널
 * 원본 테이블: fact_wishlist
 */
@Data
@Entity
@Table(name = "fact_wishlist")
public class FactWishlist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "wishlist_id")
    private Long wishlistId;
    @Column(name = "customer_id", nullable = false)
    private String customerId;
    @Column(name = "product_id", nullable = false)
    private String productId;
    @Column(name = "added_at", nullable = false)
    private LocalDateTime addedAt;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
