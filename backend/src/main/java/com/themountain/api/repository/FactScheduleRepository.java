package com.themountain.api.repository;

import com.themountain.api.entity.FactSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface FactScheduleRepository extends JpaRepository<FactSchedule, Long> {

    // 해당 월과 겹치는 일정 전부 조회 (시작일 ≤ 월 말일 AND 종료일 ≥ 월 초일)
    @Query("SELECT s FROM FactSchedule s WHERE s.startDate <= :lastDay AND s.endDate >= :firstDay ORDER BY s.startDate")
    List<FactSchedule> findByMonthRange(@Param("firstDay") LocalDate firstDay, @Param("lastDay") LocalDate lastDay);
}
