package com.themountain.api.repository;

import com.themountain.api.entity.FactAttendance;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface FactAttendanceRepository
        extends JpaRepository<FactAttendance, Long> {

    // 직원별 근태 기록 조회 (최신 근무일순)
    List<FactAttendance> findByEmployeeIdOrderByWorkDateDesc(
            String employeeId
    );

    // 직원별 근태 목록(페이지). 정렬은 호출하는 쪽이 Pageable 로 정한다.
    Page<FactAttendance> findByEmployeeId(String employeeId, Pageable pageable);

    // 특정 날짜 직원 근태 기록 조회 (출퇴근 중복 방지 및 퇴근 처리용)
    Optional<FactAttendance> findByEmployeeIdAndWorkDate(
            String employeeId, LocalDate workDate
    );

    boolean existsByEmployeeIdAndWorkDate(String employeeId, LocalDate workDate);

    boolean existsByEmployeeIdAndWorkDateAndAttendanceIdNot(String employeeId, LocalDate workDate, Long attendanceId);
}
