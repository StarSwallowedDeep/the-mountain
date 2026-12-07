package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: A. HR / 인사
 * 원본 테이블: dim_recruit_channel
 */
@Data
@Entity
@Table(name = "dim_recruit_channel")
public class DimRecruitChannel {

    @Id
    @Column(name = "channel_id")
    private String channelId;
    @Column(name = "channel_name", nullable = false)
    private String channelName;  // 사람인/원티드/추천/헤드헌팅 등
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
