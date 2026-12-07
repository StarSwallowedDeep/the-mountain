package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: C. 이벤트 / 프로모션 기획
 * 원본 테이블: dim_event
 */
@Data
@Entity
@Table(name = "dim_event")
public class DimEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "event_id")
    private Long eventId;
    @Column(name = "event_name", nullable = false)
    private String eventName;
    @Column(name = "event_type", nullable = false)
    private String eventType;  // 시즌세일/블프/창립기념/공동구매
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;
    @Column(name = "channel_id")
    private String channelId;
    // 연결하면 이벤트 매출 집계가 그 프로모션 대상 상품만 본다. 비면 기간 전체 매출을 본다.
    @Column(name = "promotion_id")
    private Long promotionId;
    // 지정하면 이벤트 매출 집계가 이 카테고리(대분류면 하위 중분류 포함)의 상품만 본다. 비면 카테고리 조건 없음.
    @Column(name = "target_category_id")
    private Long targetCategoryId;
    @Column(name = "image_url", length = 500)
    private String imageUrl;
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    @Column(name = "link_url", length = 300)
    private String linkUrl;
    @Column(name = "is_active", nullable = false)
    private String isActive = "Y";
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
