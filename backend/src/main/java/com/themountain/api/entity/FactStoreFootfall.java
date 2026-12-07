package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: P. 매장 운영
 * 원본 테이블: fact_store_footfall
 */
@Data
@Entity
@Table(name = "fact_store_footfall")
public class FactStoreFootfall {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "footfall_id")
    private Long footfallId;
    @Column(name = "store_id", nullable = false)
    private Long storeId;
    @Column(name = "visit_date", nullable = false)
    private LocalDate visitDate;
    @Column(name = "visitor_count", nullable = false)
    private Integer visitorCount;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
