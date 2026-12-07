package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: G. 고객 / CRM / CS
 * 원본 테이블: fact_cs_inquiry
 */
@Data
@Entity
@Table(name = "fact_cs_inquiry")
public class FactCsInquiry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "inquiry_id")
    private Long inquiryId;
    @Column(name = "customer_id", nullable = false)
    private String customerId;
    @Column(name = "order_item_id")
    private Long orderItemId;
    @Column(name = "inquiry_type", nullable = false)
    private String inquiryType;  // 배송/환불/품질/일반
    @Column(name = "title", nullable = false, length = 200)
    private String title;
    @Column(name = "content", columnDefinition = "TEXT")
    private String content;
    @Column(name = "reply", columnDefinition = "TEXT")
    private String reply;
    @Column(name = "replied_at")
    private LocalDateTime repliedAt;
    @Column(name = "status", nullable = false)
    private String status;  // 접수/처리중/완료
    @Column(name = "created_date", nullable = false)
    private LocalDate createdDate;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
