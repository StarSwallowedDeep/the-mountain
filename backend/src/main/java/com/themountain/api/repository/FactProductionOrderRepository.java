package com.themountain.api.repository;

import com.themountain.api.entity.FactProductionOrder;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FactProductionOrderRepository extends JpaRepository<FactProductionOrder, String> {
    /** 상태를 검사·전환하기 전에 생산 주문 행을 FOR UPDATE 로 잠근다. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from FactProductionOrder o where o.prodOrderId = :prodOrderId")
    Optional<FactProductionOrder> findByIdForUpdate(@Param("prodOrderId") String prodOrderId);
}
