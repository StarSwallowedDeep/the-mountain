package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/** 주문 확정 후 배송 시작 전까지 판매 가능 수량을 보호하는 재고 예약. 실물 재고 원장과 분리한다. */
@Data
@Entity
@Table(name = "fact_inventory_reservation",
       uniqueConstraints = @UniqueConstraint(name = "uk_inv_reservation_order_product", columnNames = {"order_id", "product_id"}),
       indexes = @Index(name = "idx_inv_reservation_product_status", columnList = "product_id, status"))
public class FactInventoryReservation {

    public static final String ACTIVE = "ACTIVE";
    public static final String RELEASED = "RELEASED";
    public static final String CONSUMED = "CONSUMED";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reservation_id")
    private Long reservationId;

    @Column(name = "order_id", nullable = false, length = 50)
    private String orderId;

    @Column(name = "product_id", nullable = false, length = 50)
    private String productId;

    // 예약한 창고. 이 창고에서만 출고한다(분할 출고 없음). 창고 구분 도입 전 행은 비어 있다.
    @Column(name = "warehouse_id", length = 50)
    private String warehouseId;

    @Column(name = "qty", nullable = false)
    private Integer qty;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
