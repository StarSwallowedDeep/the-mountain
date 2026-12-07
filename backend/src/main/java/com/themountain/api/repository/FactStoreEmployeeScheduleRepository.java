package com.themountain.api.repository;

import com.themountain.api.entity.FactStoreEmployeeSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FactStoreEmployeeScheduleRepository
        extends JpaRepository<FactStoreEmployeeSchedule, Long> {

    // 직원별 매장 근무 일정 조회 (최신 근무일순)
    List<FactStoreEmployeeSchedule> findByEmployeeIdOrderByWorkDateDesc(
            String employeeId
    );
}
