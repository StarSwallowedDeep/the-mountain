package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: P. 매장 운영
 * 원본 테이블: fact_store_employee_schedule
 */
@Data
@Entity
@Table(name = "fact_store_employee_schedule")
public class FactStoreEmployeeSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "schedule_id")
    private Long scheduleId;
    @Column(name = "store_id", nullable = false)
    private Long storeId;
    @Column(name = "employee_id", nullable = false)
    private String employeeId;
    @Column(name = "work_date", nullable = false)
    private LocalDate workDate;
    @Column(name = "shift", nullable = false)
    private String shift;  // 오픈/미들/마감
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
