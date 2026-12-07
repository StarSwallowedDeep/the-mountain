package com.themountain.api.repository;

import com.themountain.api.entity.DimCostCenter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DimCostCenterRepository extends JpaRepository<DimCostCenter, String> {
}
