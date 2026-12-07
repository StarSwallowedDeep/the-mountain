package com.themountain.api.repository;

import com.themountain.api.entity.DimEmployee;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DimEmployeeRepository extends JpaRepository<DimEmployee, String> {

    // 연차 한도 검증 전 같은 직원의 동시 등록을 막기 위한 행 잠금
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM DimEmployee e WHERE e.employeeId = :employeeId")
    Optional<DimEmployee> findByEmployeeIdForUpdate(@Param("employeeId") String employeeId);

    // 인건비 계산용: 기간 중 하루라도 재직한 직원 (입사일 <= 말일, 퇴사일 없음 또는 >= 1일)
    @Query("SELECT e FROM DimEmployee e WHERE e.joinDate <= :end AND (e.resignDate IS NULL OR e.resignDate >= :start)")
    List<DimEmployee> findEmployedBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);

    // 인원 스냅샷용: 기준일 현재 재직자 (입사일 <= 기준일, 퇴사일 없음 또는 퇴사일 >= 기준일)
    @Query("SELECT e FROM DimEmployee e WHERE e.joinDate <= :asOf AND (e.resignDate IS NULL OR e.resignDate >= :asOf)")
    List<DimEmployee> findEmployedOn(@Param("asOf") LocalDate asOf);
}
