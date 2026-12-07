package com.themountain.api.repository;

import com.themountain.api.entity.FactSettlement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FactSettlementRepository extends JpaRepository<FactSettlement, Long> {
}
