package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: F. 채널 / 판매 / 정산
 * 원본 테이블: dim_store
 */
@Data
@Entity
@Table(name = "dim_store")
public class DimStore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "store_id")
    private Long storeId;
    @Column(name = "store_name", nullable = false)
    private String storeName;
    @Column(name = "channel_id", nullable = false)
    private String channelId;
    @Column(name = "region", nullable = false)
    private String region;
    @Column(name = "store_grade")
    private String storeGrade;  // 상권등급 A/B/C
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
