package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 도메인: T. 인증/계정
 * 원본 테이블: sys_login_account
 */
@Data
@Entity
@Table(name = "sys_login_account")
public class SysLoginAccount {

    @Id
    @Column(name = "account_id")
    private String accountId;
    @Column(name = "account_type", nullable = false)
    private String accountType;  // 직원/고객
    @Column(name = "ref_id", nullable = false)
    private String refId;  // account_type이 직원이면 employee_id, 고객이면 customer_id
    @Column(name = "email", nullable = false)
    private String email;
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;
    @Column(name = "status", nullable = false)
    private String status;  // 활성/휴면/탈퇴
    @Column(name = "role")
    private String role;  // SUPER_ADMIN / MANAGER / STAFF
    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
