package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: O. 재고/물류 트랜잭션 확장
 * 원본 테이블: fact_inventory_transaction
 */
@Data
@Entity
@Table(name = "fact_inventory_transaction",
       indexes = @Index(name = "idx_inv_txn_product_loc", columnList = "product_id, location_id"))
public class FactInventoryTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "txn_id")
    private Long txnId;
    @Column(name = "product_id", nullable = false)
    private String productId;
    @Column(name = "location_type", nullable = false)
    private String locationType;  // 창고/매장
    @Column(name = "location_id", nullable = false)
    private String locationId;
    @Column(name = "txn_type", nullable = false)
    private String txnType;  // 입고/출고/이동/조정
    @Column(name = "qty", nullable = false)
    private Integer qty;  // 증감(음수 가능)
    @Column(name = "status_code")
    private String statusCode;
    @Column(name = "ref_type", length = 20)
    private String refType;  // 입고/입고취소/주문/반품/교환/실사보정 등 발생 원천
    @Column(name = "ref_id", length = 50)
    private String refId;    // 원천 번호 (stock_in_id, order_id 등)
    @Column(name = "txn_date", nullable = false)
    private LocalDateTime txnDate;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
