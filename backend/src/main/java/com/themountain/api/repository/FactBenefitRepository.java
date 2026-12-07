package com.themountain.api.repository;

import com.themountain.api.entity.FactBenefit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface FactBenefitRepository extends JpaRepository<FactBenefit, Long> {

    // 직원별 복지 사용 내역 조회 (최신 사용일순)
    List<FactBenefit> findByEmployeeIdOrderByUsedDateDesc(String employeeId);

    // 인건비 계산용: 기간 내 복지 사용 내역
    @Query("SELECT b FROM FactBenefit b WHERE b.usedDate BETWEEN :start AND :end")
    List<FactBenefit> findUsedBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);
}