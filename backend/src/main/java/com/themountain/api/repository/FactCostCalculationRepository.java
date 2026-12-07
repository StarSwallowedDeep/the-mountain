package com.themountain.api.repository;

import com.themountain.api.entity.FactCostCalculation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface FactCostCalculationRepository extends JpaRepository<FactCostCalculation, Long> {

    boolean existsByProductIdAndCostDate(String productId, LocalDate costDate);

// 판매일 이전(포함)의 가장 최근 원가. 없으면 empty → 판매 실적 기록 보류
    Optional<FactCostCalculation> findFirstByProductIdAndCostDateLessThanEqualOrderByCostDateDescCostIdDesc(
            String productId, LocalDate costDate);
}
