package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: O. 재고/물류 트랜잭션 확장
 * 원본 테이블: fact_delivery
 */
@Data
@Entity
@Table(name = "fact_delivery")
public class FactDelivery {

    @Id
    @Column(name = "delivery_id")
    private String deliveryId;
    @Column(name = "order_id", nullable = false)
    private String orderId;
    @Column(name = "carrier")
    private String carrier;  // 택배사
    @Column(name = "tracking_no")
    private String trackingNo;
    @Column(name = "shipped_date")
    private LocalDate shippedDate;
    @Column(name = "delivered_date")
    private LocalDate deliveredDate;
    @Column(name = "status", nullable = false)
    private String status;  // 준비중/배송중/배송완료/배송취소
    @Column(name = "delivery_type", nullable = false)
    private String deliveryType = "NORMAL";
    @Column(name = "parent_delivery_id")
    private String parentDeliveryId;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
