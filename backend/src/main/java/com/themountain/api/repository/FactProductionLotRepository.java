package com.themountain.api.repository;

import com.themountain.api.entity.FactProductionLot;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FactProductionLotRepository extends JpaRepository<FactProductionLot, String> {
    boolean existsByProdOrderId(String prodOrderId);
    // 완료 여부 필터: endDate 유무로 판단한다 (LOT 에는 별도 상태 필드가 없다)
    Page<FactProductionLot> findByEndDateIsNull(Pageable pageable);
    Page<FactProductionLot> findByEndDateIsNotNull(Pageable pageable);

    // 반품·불량의 누적 검사 전에 LOT 행을 FOR UPDATE 로 잠가 같은 LOT 의 동시 등록을 직렬화한다.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from FactProductionLot l where l.lotId = :lotId")
    Optional<FactProductionLot> findByIdForUpdate(@Param("lotId") String lotId);

    // 생산 주문 상태 자동 전환용: 아직 완료되지 않은 LOT 수, 완료된 LOT 존재 여부, LOT 수량 합계
    long countByProdOrderIdAndEndDateIsNull(String prodOrderId);

    boolean existsByProdOrderIdAndEndDateIsNotNull(String prodOrderId);

    @Query("select coalesce(sum(l.lotQty), 0) from FactProductionLot l where l.prodOrderId = :prodOrderId")
    long sumLotQtyByProdOrderId(@Param("prodOrderId") String prodOrderId);
}
