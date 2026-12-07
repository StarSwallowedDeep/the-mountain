package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 장바구니 항목.
 * 가격은 저장하지 않고 상품 마스터 가격 이력에서 조회한다.
 */
@Data
@Entity
@Table(name = "fact_cart")
public class FactCart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cart_id")
    private Long cartId;
    @Column(name = "customer_id")
    private String customerId;
    @Column(name = "guest_id", length = 100)
    private String guestId;
    @Column(name = "product_id", nullable = false)
    private String productId;
    @Column(name = "product_name", length = 200)
    private String productName;
    @Column(name = "product_image", length = 500)
    private String productImage;
    @Column(name = "color", length = 50)
    private String color;
    @Column(name = "size", length = 20)
    private String size;
    @Column(name = "qty", nullable = false)
    private Integer qty;
    @Column(name = "added_at", nullable = false)
    private LocalDateTime addedAt;
    @Column(name = "status", nullable = false)
    private String status;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
