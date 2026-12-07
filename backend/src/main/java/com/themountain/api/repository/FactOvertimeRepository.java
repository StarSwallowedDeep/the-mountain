package com.themountain.api.repository;

import com.themountain.api.entity.FactOvertime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FactOvertimeRepository extends JpaRepository<FactOvertime, Long> {

    // 직원별 초과근무 기록 조회 (최신 근무일순)
    List<FactOvertime> findByEmployeeIdOrderByWorkDateDesc(
            String employeeId
    );
}
