package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: G. 고객 / CRM / CS
 * 원본 테이블: fact_review
 */
@Data
@Entity
@Table(name = "fact_review")
public class FactReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "review_id")
    private Long reviewId;
    @Column(name = "customer_id", nullable = false)
    private String customerId;
    @Column(name = "product_id", nullable = false)
    private String productId;
    @Column(name = "rating", nullable = false)
    private Integer rating;  // 1~5
    @Column(name = "content", columnDefinition = "TEXT")
    private String content;
    @Column(name = "created_date", nullable = false)
    private LocalDate createdDate;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
