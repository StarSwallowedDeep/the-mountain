package com.themountain.api.repository;

import com.themountain.api.entity.SysLoginAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Collection;
import java.time.LocalDateTime;

@Repository
public interface SysLoginAccountRepository extends JpaRepository<SysLoginAccount, String> {
    Optional<SysLoginAccount> findByEmail(String email);
    Optional<SysLoginAccount> findByEmailAndStatus(String email, String status);
    Optional<SysLoginAccount> findByEmailAndAccountType(String email, String accountType);
    Optional<SysLoginAccount> findByRefId(String refId);
    List<SysLoginAccount> findByAccountTypeAndRefIdIn(String accountType, Collection<String> refIds);
    long countByAccountTypeAndRoleAndStatus(String accountType, String role, String status);
    Optional<SysLoginAccount> findByEmailAndAccountTypeAndStatus(String email, String accountType, String status);

    /** 휴면 전환 대상 직원: 슈퍼관리자 제외, 로그인 기록이 없는(null) 계정은 제외 */
    @org.springframework.data.jpa.repository.Query("SELECT a.accountId FROM SysLoginAccount a "
            + "WHERE a.accountType = '직원' AND a.status = '활성' "
            + "AND (a.role IS NULL OR a.role <> 'SUPER_ADMIN') "
            + "AND a.lastLoginAt IS NOT NULL AND a.lastLoginAt < :cutoff")
    List<String> findDormantEmployeeAccountIds(
            @org.springframework.data.repository.query.Param("cutoff") LocalDateTime cutoff);

    boolean existsByEmail(String email);
    boolean existsByEmailAndStatus(String email, String status);
}
