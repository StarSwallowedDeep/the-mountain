package com.themountain.api.repository;

import com.themountain.api.entity.FactRecruitment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FactRecruitmentRepository
        extends JpaRepository<FactRecruitment, Long> {

    // 직원별 채용 기록 조회 (지원일 최신순)
    List<FactRecruitment> findByEmployeeIdOrderByApplyDateDesc(
            String employeeId
    );
}
