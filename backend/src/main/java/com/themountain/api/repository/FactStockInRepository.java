package com.themountain.api.repository;

import com.themountain.api.entity.FactStockIn;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FactStockInRepository extends JpaRepository<FactStockIn, Long> {
    boolean existsByProdOrderId(String prodOrderId);

    // 생산 주문별 생산입고 누적 수량 (없으면 0)
    @Query("SELECT COALESCE(SUM(s.qty), 0) FROM FactStockIn s WHERE s.sourceType = '생산입고' AND s.prodOrderId = :prodOrderId")
    long sumProductionInQty(@Param("prodOrderId") String prodOrderId);
}
