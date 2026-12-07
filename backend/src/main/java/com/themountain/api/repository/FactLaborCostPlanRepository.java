package com.themountain.api.repository;

import com.themountain.api.entity.FactLaborCostPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FactLaborCostPlanRepository extends JpaRepository<FactLaborCostPlan, Long> {
}
