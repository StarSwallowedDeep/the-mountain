package com.themountain.api.repository;

import com.themountain.api.entity.FactMaterialReturn;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface FactMaterialReturnRepository extends JpaRepository<FactMaterialReturn, Long> {
    boolean existsByLotId(String lotId);

    /** 같은 LOT·같은 소재의 누적 반품 수량 (없으면 0) */
    @Query("select coalesce(sum(r.returnedQty), 0) from FactMaterialReturn r where r.lotId = :lotId and r.materialId = :materialId")
    BigDecimal sumReturnedQty(@Param("lotId") String lotId, @Param("materialId") Long materialId);
}
