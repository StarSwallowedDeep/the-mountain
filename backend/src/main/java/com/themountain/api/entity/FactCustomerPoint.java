package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: Q. 마케팅/CRM 퍼널
 * 원본 테이블: fact_customer_point
 */
@Data
@Entity
@Table(name = "fact_customer_point")
public class FactCustomerPoint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "point_txn_id")
    private Long pointTxnId;
    @Column(name = "customer_id", nullable = false)
    private String customerId;
    @Column(name = "point_change", nullable = false)
    private Integer pointChange;  // 적립(+)/사용(-)
    @Column(name = "reason")
    private String reason;
    @Column(name = "point_type")
    private String pointType;  // MILEAGE (적립·사용·취소 반환 모두 이 값)
    @Column(name = "txn_date", nullable = false)
    private LocalDateTime txnDate;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
