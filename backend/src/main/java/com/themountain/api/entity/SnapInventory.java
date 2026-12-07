package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: E. 입출고 / 재고 / 물류
 * 원본 테이블: snap_inventory
 */
@Data
@Entity
@Table(name = "snap_inventory")
public class SnapInventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "snapshot_id")
    private Long snapshotId;
    @Column(name = "snapshot_date", nullable = false)
    private LocalDate snapshotDate;
    @Column(name = "product_id", nullable = false)
    private String productId;  // SKU 단위(사이즈/컬러 포함)
    @Column(name = "location_type", nullable = false)
    private String locationType;  // 창고/매장
    @Column(name = "location_id", nullable = false)
    private String locationId;
    @Column(name = "qty_on_hand", nullable = false)
    private Integer qtyOnHand;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
