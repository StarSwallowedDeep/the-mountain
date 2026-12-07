package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: O. 재고/물류 트랜잭션 확장
 * 원본 테이블: fact_delivery_tracking
 */
@Data
@Entity
@Table(name = "fact_delivery_tracking")
public class FactDeliveryTracking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tracking_id")
    private Long trackingId;
    @Column(name = "delivery_id", nullable = false)
    private String deliveryId;
    @Column(name = "status", nullable = false)
    private String status;  // 집화/간선이동/배송출발/배송완료
    @Column(name = "location")
    private String location;
    @Column(name = "tracked_at", nullable = false)
    private LocalDateTime trackedAt;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
