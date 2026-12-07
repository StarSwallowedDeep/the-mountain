package com.themountain.api.repository;

import com.themountain.api.entity.FactBonus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface FactBonusRepository extends JpaRepository<FactBonus, Long> {

    // 직원별 상여 지급 내역 조회 (최신 지급일순)
    List<FactBonus> findByEmployeeIdOrderByPaidDateDesc(String employeeId);

    // 인건비 계산용: 기간 내 상여 지급 내역
    @Query("SELECT b FROM FactBonus b WHERE b.paidDate BETWEEN :start AND :end")
    List<FactBonus> findPaidBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);
}