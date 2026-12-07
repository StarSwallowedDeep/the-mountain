package com.themountain.api.repository;

import com.themountain.api.entity.FactProductionPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FactProductionPlanRepository extends JpaRepository<FactProductionPlan, Long> {
}
