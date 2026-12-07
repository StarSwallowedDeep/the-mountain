package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: M. 상품마스터 세분화 + 가격이력
 * 원본 테이블: dim_price_policy
 */
@Data
@Entity
@Table(name = "dim_price_policy")
public class DimPricePolicy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "policy_id")
    private Long policyId;
    @Column(name = "policy_name", nullable = false)
    private String policyName;  // 정상가/시즌할인/이월/특가
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
