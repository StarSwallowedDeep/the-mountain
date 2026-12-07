package com.themountain.api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "dim_homepage_content")
public class DimHomepageContent {

    @Id
    @Column(name = "section_code", length = 30)
    private String sectionCode;

    @Column(name = "eyebrow", length = 200)
    private String eyebrow;

    @Column(name = "title", length = 1000)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "button_text", length = 150)
    private String buttonText;

    @Column(name = "button_link", length = 500)
    private String buttonLink;

    @Column(name = "image_url", length = 1000)
    private String imageUrl;

    @Column(name = "visible_yn", nullable = false, length = 1)
    private String visibleYn = "Y"; // 쇼핑몰 노출 여부(Y/N). 메인 히어로 1(HERO)은 항상 Y

    @Column(name = "text_color", length = 30)
    private String textColor;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
