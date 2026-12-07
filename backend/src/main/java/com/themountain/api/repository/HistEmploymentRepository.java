package com.themountain.api.repository;

import com.themountain.api.entity.HistEmployment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HistEmploymentRepository
        extends JpaRepository<HistEmployment, Long> {

    // 특정 직원의 인사 이력을 최신 날짜순으로 조회
    List<HistEmployment> findByEmployeeIdOrderByEventDateDesc(
            String employeeId
    );

    long countByEmployeeIdAndEventType(String employeeId, String eventType);
}
