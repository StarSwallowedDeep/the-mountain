package com.themountain.api.repository;

import com.themountain.api.entity.FactStockAdjustment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FactStockAdjustmentRepository extends JpaRepository<FactStockAdjustment, Long> {
}
