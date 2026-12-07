package com.themountain.api.repository;

import com.themountain.api.entity.FactTraining;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FactTrainingRepository
        extends JpaRepository<FactTraining, Long> {

    // 직원별 교육 이력 조회 (최신 교육일순)
    List<FactTraining> findByEmployeeIdOrderByTrainingDateDesc(
            String employeeId
    );
}
