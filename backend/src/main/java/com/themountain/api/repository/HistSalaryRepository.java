package com.themountain.api.repository;

import com.themountain.api.entity.HistSalary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface HistSalaryRepository extends JpaRepository<HistSalary, Long> {

    // 인건비 계산용: 기준일까지 적용된 급여 행을 직원별·적용일 오름차순으로 조회
    @Query("SELECT s FROM HistSalary s WHERE s.salaryType = :salaryType AND s.effectiveDate <= :asOf "
            + "ORDER BY s.employeeId ASC, s.effectiveDate ASC, s.salaryId ASC")
    List<HistSalary> findEffectiveUntil(@Param("salaryType") String salaryType, @Param("asOf") LocalDate asOf);

    // 인상률 계산용: 같은 직원·급여유형에서 적용일 이전(미포함) 중 가장 최근 행
    Optional<HistSalary> findFirstByEmployeeIdAndSalaryTypeAndEffectiveDateLessThanOrderByEffectiveDateDescSalaryIdDesc(
            String employeeId, String salaryType, LocalDate effectiveDate);
}