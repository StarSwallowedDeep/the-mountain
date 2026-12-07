package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: B. 영업기획 / 영업관리
 * 원본 테이블: dim_sales_org
 */
@Data
@Entity
@Table(name = "dim_sales_org")
public class DimSalesOrg {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "sales_org_id")
    private Long salesOrgId;

    @Column(name = "org_id", nullable = false)
    private Long orgId;

    @Column(name = "manager_employee_id", nullable = false)
    private String managerEmployeeId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
