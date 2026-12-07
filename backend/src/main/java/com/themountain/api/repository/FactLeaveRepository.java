package com.themountain.api.repository;

import com.themountain.api.entity.FactLeave;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface FactLeaveRepository extends JpaRepository<FactLeave, Long> {

    // 같은 직원의 기간이 겹치는 휴가가 있는지(새 기간의 종료일 이전에 시작하고 시작일 이후에 끝나는 휴가)
    boolean existsByEmployeeIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            String employeeId, LocalDate endDate, LocalDate startDate
    );

    // 직원별 휴가 기록 조회 (시작일 최신순)
    List<FactLeave> findByEmployeeIdOrderByStartDateDesc(
            String employeeId
    );

    // 기간(시작일 기준) 내 특정 유형 휴가의 사용 일수 합계
    @Query("SELECT COALESCE(SUM(l.days), 0) FROM FactLeave l "
            + "WHERE l.employeeId = :employeeId AND l.leaveType = :leaveType "
            + "AND l.startDate >= :from AND l.startDate <= :to")
    BigDecimal sumDaysInPeriod(
            @Param("employeeId") String employeeId,
            @Param("leaveType") String leaveType,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to
    );
}
