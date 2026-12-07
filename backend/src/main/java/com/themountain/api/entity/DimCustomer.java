package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: F. 채널 / 판매 / 정산
 * 원본 테이블: dim_customer
 */
@Data
@Entity
@Table(name = "dim_customer")
public class DimCustomer {

    @Id
    @Column(name = "customer_id")
    private String customerId;
    @Column(name = "name", nullable = false)
    private String name;
    @Column(name = "join_date", nullable = false)
    private LocalDate joinDate;
    @Column(name = "gender")
    private String gender;
    @Column(name = "birth_date")
    private LocalDate birthDate;
    @Column(name = "grade")
    private String grade;
    @Column(name = "zipcode")
    private String zipcode;
    @Column(name = "address")
    private String address;
    @Column(name = "withdrawal_cd")
    private String withdrawalCd;
    @Column(name = "withdrawal_dt")
    private LocalDateTime withdrawalDt;
    @Column(name = "last_visit_dt")
    private LocalDateTime lastVisitDt;
    @Column(name = "dormancy_yn")
    private String dormancyYn;  // Y/N
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
