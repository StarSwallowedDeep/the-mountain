package com.themountain.api.repository;

import com.themountain.api.entity.FactMaterialIssue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface FactMaterialIssueRepository extends JpaRepository<FactMaterialIssue, Long> {
    boolean existsByLotId(String lotId);

    /** 같은 LOT·같은 소재의 누적 출고 수량 (없으면 0) */
    @Query("select coalesce(sum(i.issuedQty), 0) from FactMaterialIssue i where i.lotId = :lotId and i.materialId = :materialId")
    BigDecimal sumIssuedQty(@Param("lotId") String lotId, @Param("materialId") Long materialId);

    boolean existsByLotIdAndMaterialId(String lotId, Long materialId);
}
