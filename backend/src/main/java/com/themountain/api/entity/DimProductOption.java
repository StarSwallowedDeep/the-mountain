package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(
    name = "dim_product_option",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_product_option_sku",
            columnNames = {"sku_product_id"}
        ),
        @UniqueConstraint(
            name = "uk_product_option_combination",
            columnNames = {"master_product_id", "color", "size"}
        )
    },
    indexes = {
        @Index(
            name = "idx_product_option_master",
            columnList = "master_product_id"
        ),
        @Index(
            name = "idx_product_option_sku",
            columnList = "sku_product_id"
        )
    }
)
public class DimProductOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "option_id")
    private Long optionId;

    // 신규 상품 마스터 ID
    @Column(name = "master_product_id", nullable = false, length = 50)
    private String masterProductId;

    // 기존 dim_product의 productId (재고·주문 연결 유지)
    @Column(name = "sku_product_id", nullable = false, length = 50)
    private String skuProductId;

    @Column(name = "sku_code", nullable = false, length = 100)
    private String skuCode;

    @Column(name = "color", nullable = false, length = 50)
    private String color;

    @Column(name = "size", nullable = false, length = 20)
    private String size;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
