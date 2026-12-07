package com.themountain.api.repository;

import com.themountain.api.entity.FactSalesPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface FactSalesPlanRepository extends JpaRepository<FactSalesPlan, Long> {

    @Query("SELECT SUM(p.targetAmount) FROM FactSalesPlan p WHERE p.salesOrgId = :salesOrgId AND p.fiscalYear = :year AND p.month = :month")
    BigDecimal sumTargetBySalesOrgAndYearMonth(@Param("salesOrgId") Long salesOrgId, @Param("year") Integer year, @Param("month") Integer month);
}
