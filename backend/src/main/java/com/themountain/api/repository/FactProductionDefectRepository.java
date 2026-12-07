package com.themountain.api.repository;

import com.themountain.api.entity.FactProductionDefect;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FactProductionDefectRepository extends JpaRepository<FactProductionDefect, Long> {
    boolean existsByLotId(String lotId);

    // 같은 LOT 의 누적 불량 수량 (없으면 0). 불량 등록 시 LOT 수량 초과 검사에 쓴다.
    @Query("SELECT COALESCE(SUM(d.defectQty), 0) FROM FactProductionDefect d WHERE d.lotId = :lotId")
    long sumDefectQtyByLot(@Param("lotId") String lotId);
}
