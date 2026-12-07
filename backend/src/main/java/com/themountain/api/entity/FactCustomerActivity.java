package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: Q. 마케팅/CRM 퍼널
 * 원본 테이블: fact_customer_activity
 */
@Data
@Entity
@Table(name = "fact_customer_activity")
public class FactCustomerActivity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "activity_id")
    private Long activityId;
    @Column(name = "customer_id", nullable = false)
    private String customerId;
    @Column(name = "activity_type", nullable = false)
    private String activityType;  // 로그인/리뷰작성/문의/쿠폰사용
    @Column(name = "activity_date", nullable = false)
    private LocalDateTime activityDate;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
