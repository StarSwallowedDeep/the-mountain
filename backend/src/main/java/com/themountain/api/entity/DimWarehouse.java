package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: E. 입출고 / 재고 / 물류
 * 원본 테이블: dim_warehouse
 */
@Data
@Entity
@Table(name = "dim_warehouse")
public class DimWarehouse {

    @Id
    @Column(name = "warehouse_id")
    private String warehouseId;
    @Column(name = "warehouse_name", nullable = false)
    private String warehouseName;
    @Column(name = "region")
    private String region;
    // 판매용 창고(Y)만 판매 가능 재고·주문 출고 대상이다.
    @Column(name = "sellable_yn", length = 1, nullable = false)
    private String sellableYn = "Y";
    // 주문 시 판매용 창고 중 숫자가 작은 창고부터 재고를 확인한다.
    @Column(name = "ship_priority")
    private Integer shipPriority;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
