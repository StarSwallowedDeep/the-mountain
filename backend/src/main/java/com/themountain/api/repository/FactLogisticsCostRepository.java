package com.themountain.api.repository;

import com.themountain.api.entity.FactLogisticsCost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FactLogisticsCostRepository extends JpaRepository<FactLogisticsCost, Long> {
}
