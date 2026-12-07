package com.themountain.api.repository;

import com.themountain.api.entity.DimCustomer;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Repository
public interface DimCustomerRepository extends JpaRepository<DimCustomer, String>, JpaSpecificationExecutor<DimCustomer> {

    /** 포인트 사용처럼 고객 단위로 직렬화해야 하는 처리에서 고객 행을 잠근다. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM DimCustomer c WHERE c.customerId = :customerId")
    Optional<DimCustomer> findByCustomerIdForUpdate(@Param("customerId") String customerId);

    /** 휴면 전환 대상: 탈퇴·비회원·이미 휴면이 아닌 고객 중 마지막 방문(없으면 가입일)이 기준보다 오래된 고객 */
    @Query("SELECT c.customerId FROM DimCustomer c WHERE c.customerId <> 'GUEST' "
            + "AND (c.withdrawalCd IS NULL OR c.withdrawalCd = '') "
            + "AND (c.dormancyYn IS NULL OR c.dormancyYn <> 'Y') "
            + "AND ((c.lastVisitDt IS NOT NULL AND c.lastVisitDt < :cutoff) "
            + "OR (c.lastVisitDt IS NULL AND c.joinDate < :cutoffDate))")
    List<String> findDormancyTargetIds(@Param("cutoff") LocalDateTime cutoff,
                                       @Param("cutoffDate") LocalDate cutoffDate);

    @Query("SELECT COUNT(c) FROM DimCustomer c WHERE c.customerId <> 'GUEST' AND (c.withdrawalCd IS NULL OR c.withdrawalCd = '')")
    long countActiveCustomers();

    @Query("SELECT c FROM DimCustomer c WHERE c.withdrawalCd IS NULL OR c.withdrawalCd = ''")
    List<DimCustomer> findAllActiveCustomers();

    @Query("SELECT c FROM DimCustomer c WHERE (c.withdrawalCd IS NULL OR c.withdrawalCd = '') AND c.grade = :grade")
    List<DimCustomer> findActiveCustomersByGrade(@Param("grade") String grade);

    @Query("SELECT c FROM DimCustomer c WHERE (c.withdrawalCd IS NULL OR c.withdrawalCd = '') AND c.customerId <> 'GUEST' AND (LOWER(c.customerId) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%'))) ORDER BY c.createdAt DESC, c.customerId DESC")
    List<DimCustomer> searchActiveCustomers(@Param("keyword") String keyword, Pageable pageable);
}
