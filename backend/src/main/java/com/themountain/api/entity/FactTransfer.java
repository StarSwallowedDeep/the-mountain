package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: O. 재고/물류 트랜잭션 확장
 * 원본 테이블: fact_transfer
 */
@Data
@Entity
@Table(name = "fact_transfer")
public class FactTransfer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "transfer_id")
    private Long transferId;
    @Column(name = "product_id", nullable = false)
    private String productId;
    @Column(name = "from_warehouse_id", nullable = false)
    private String fromWarehouseId;
    @Column(name = "to_warehouse_id", nullable = false)
    private String toWarehouseId;
    @Column(name = "qty", nullable = false)
    private Integer qty;
    @Column(name = "transfer_date", nullable = false)
    private LocalDate transferDate;
    @Column(name = "status", nullable = false)
    private String status;  // 완료/취소 (서버가 등록 시 완료, 이동 취소 시 취소로 바꾼다)
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
