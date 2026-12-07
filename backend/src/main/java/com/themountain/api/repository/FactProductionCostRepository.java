package com.themountain.api.repository;

import com.themountain.api.entity.FactProductionCost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FactProductionCostRepository extends JpaRepository<FactProductionCost, Long> {
    boolean existsByLotId(String lotId);
}
