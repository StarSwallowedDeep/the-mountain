package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: O. 재고/물류 트랜잭션 확장
 * 원본 테이블: fact_stock_out
 */
@Data
@Entity
@Table(name = "fact_stock_out")
public class FactStockOut {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "stock_out_id")
    private Long stockOutId;
    @Column(name = "product_id", nullable = false)
    private String productId;
    // 폐기출고는 창고를 입력하지 않아 nullable
    @Column(name = "warehouse_id")
    private String warehouseId;
    @Column(name = "qty", nullable = false)
    private Integer qty;
    @Column(name = "dest_type", nullable = false)
    private String destType;  // 채널출고/매장출고/폐기출고/교환출고
    @Column(name = "stock_out_date", nullable = false)
    private LocalDate stockOutDate;
    @Column(name = "order_id")
    private String orderId;
    @Column(name = "channel_id")
    private String channelId;
    // 수동 매장출고·폐기출고 입력이 채우는 칸. 자동 생성 행에는 매장이 없어 nullable
    @Column(name = "store_id")
    private Long storeId;
    @Column(name = "reason")
    private String reason;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
