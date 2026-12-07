package com.themountain.api.repository;

import com.themountain.api.entity.FactPerformanceEvaluation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FactPerformanceEvaluationRepository extends JpaRepository<FactPerformanceEvaluation, Long> {

    // 직원별 성과 평가 조회 (최신 연도순)
    List<FactPerformanceEvaluation> findByEmployeeIdOrderByEvalYearDesc(String employeeId);
}
