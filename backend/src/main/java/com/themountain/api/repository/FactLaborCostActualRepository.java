package com.themountain.api.repository;

import com.themountain.api.entity.FactLaborCostActual;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;

@Repository
public interface FactLaborCostActualRepository extends JpaRepository<FactLaborCostActual, Long> {

    // 자동 계산 재실행 시 같은 월의 기존 행을 지우고 다시 만든다
    void deleteByYearMonthAndCostTypeIn(String yearMonth, Collection<String> costTypes);
}