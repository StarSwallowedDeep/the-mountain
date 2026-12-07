package com.themountain.api.repository;

import com.themountain.api.entity.FactMarketingCost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FactMarketingCostRepository extends JpaRepository<FactMarketingCost, Long> {
}
