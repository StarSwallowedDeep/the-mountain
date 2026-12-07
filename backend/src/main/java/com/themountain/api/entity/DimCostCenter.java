package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: S. 재무/회계
 * 원본 테이블: dim_cost_center
 */
@Data
@Entity
@Table(name = "dim_cost_center")
public class DimCostCenter {

    @Id
    @Column(name = "cost_center_id", length = 20)
    private String costCenterId; // 업무 코드이자 PK(CC001), 서버 자동 채번

    @Column(name = "cost_center_name", nullable = false)
    private String costCenterName;

    @Column(name = "org_id", nullable = false)
    private Long orgId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
