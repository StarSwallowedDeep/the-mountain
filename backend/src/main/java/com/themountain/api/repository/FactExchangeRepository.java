package com.themountain.api.repository;

import com.themountain.api.entity.FactExchange;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Collection;

@Repository
public interface FactExchangeRepository extends JpaRepository<FactExchange, Long> {

    List<FactExchange> findByOrderItemSeqIn(Collection<Long> orderItemSeqs);

    /** 검수·출고 처리 중복 실행을 막기 위해 교환 행을 잠근다. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM FactExchange e WHERE e.exchangeId = :exchangeId")
    Optional<FactExchange> findByIdForUpdate(@Param("exchangeId") Long exchangeId);

    @Query("SELECT e FROM FactExchange e JOIN FactSalesOrderItem i ON e.orderItemSeq = i.orderItemSeq WHERE i.orderId = :orderId ORDER BY e.exchangeId")
    List<FactExchange> findByOrderId(@Param("orderId") String orderId);

    @Query("SELECT COUNT(e) FROM FactExchange e JOIN FactSalesOrderItem i ON e.orderItemSeq = i.orderItemSeq " +
           "WHERE i.orderId = :orderId AND (e.status IS NULL OR e.status NOT IN ('교환완료', '거절'))")
    long countActiveByOrderId(@Param("orderId") String orderId);

    /** 한 품목에서 아직 끝나지 않은(교환완료·거절 제외) 교환 수량 합계. 남은 신청 가능 수량 계산에 쓴다. */
    @Query("SELECT COALESCE(SUM(e.qty), 0) FROM FactExchange e WHERE e.orderItemSeq = :orderItemSeq " +
           "AND (e.status IS NULL OR e.status NOT IN ('교환완료', '거절'))")
    long sumPendingQtyByOrderItemSeq(@Param("orderItemSeq") Long orderItemSeq);

    /** 여러 품목에서 아직 끝나지 않은(교환완료·거절 제외) 교환 수량 합계 [orderItemSeq, SUM(qty)] */
    @Query("SELECT e.orderItemSeq, SUM(e.qty) FROM FactExchange e WHERE e.orderItemSeq IN :orderItemSeqs " +
           "AND (e.status IS NULL OR e.status NOT IN ('교환완료', '거절')) GROUP BY e.orderItemSeq")
    List<Object[]> sumPendingQtyGroupedByOrderItemSeq(@Param("orderItemSeqs") Collection<Long> orderItemSeqs);

    List<FactExchange> findByStatusAndUpdatedAtBefore(String status, LocalDateTime threshold);
}
