package com.themountain.api.repository;

import com.themountain.api.entity.FactPurchaseOrder;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FactPurchaseOrderRepository extends JpaRepository<FactPurchaseOrder, String> {
    /** 합계를 다시 계산하기 전에 구매 주문 행을 FOR UPDATE 로 잠근다. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from FactPurchaseOrder p where p.poId = :poId")
    Optional<FactPurchaseOrder> findByIdForUpdate(@Param("poId") String poId);
}
