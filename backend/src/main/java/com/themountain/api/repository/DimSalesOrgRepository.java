package com.themountain.api.repository;

import com.themountain.api.entity.DimSalesOrg;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DimSalesOrgRepository extends JpaRepository<DimSalesOrg, Long> {
}
