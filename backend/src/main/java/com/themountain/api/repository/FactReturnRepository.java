package com.themountain.api.repository;

import com.themountain.api.entity.FactReturn;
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
public interface FactReturnRepository extends JpaRepository<FactReturn, Long> {

    List<FactReturn> findByOrderItemSeqIn(Collection<Long> orderItemSeqs);

    /** 검수 처리 중복 실행을 막기 위해 반품 행을 잠근다. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM FactReturn r WHERE r.returnId = :returnId")
    Optional<FactReturn> findByIdForUpdate(@Param("returnId") Long returnId);

    List<FactReturn> findByStatusAndUpdatedAtBefore(String status, LocalDateTime threshold);


    /** 이 품목에 접수된 반품 수량 합계(상태 무관, 없으면 0). 남은 신청 가능 수량 계산에 쓴다. */
    @Query("SELECT COALESCE(SUM(r.qty), 0) FROM FactReturn r WHERE r.orderItemSeq = :orderItemSeq")
    long sumQtyByOrderItemSeq(@Param("orderItemSeq") Long orderItemSeq);

    /** 여러 품목에 접수된 반품 수량 합계(상태 무관) [orderItemSeq, SUM(qty)] */
    @Query("SELECT r.orderItemSeq, SUM(r.qty) FROM FactReturn r WHERE r.orderItemSeq IN :orderItemSeqs GROUP BY r.orderItemSeq")
    List<Object[]> sumQtyGroupedByOrderItemSeq(@Param("orderItemSeqs") Collection<Long> orderItemSeqs);

    /** 주문에서 반품이 끝난(완료·불량) 품목별 수량 합계 [orderItemSeq, SUM(qty)] */
    @Query("SELECT r.orderItemSeq, SUM(r.qty) FROM FactReturn r JOIN FactSalesOrderItem i ON r.orderItemSeq = i.orderItemSeq " +
           "WHERE i.orderId = :orderId AND r.status IN ('완료', '불량') GROUP BY r.orderItemSeq")
    List<Object[]> sumFinishedQtyByOrderId(@Param("orderId") String orderId);

    /** 한 품목에서 반품이 끝난(완료·불량) 수량 합계 */
    @Query("SELECT COALESCE(SUM(r.qty), 0) FROM FactReturn r WHERE r.orderItemSeq = :orderItemSeq AND r.status IN ('완료', '불량')")
    long sumFinishedQtyByOrderItemSeq(@Param("orderItemSeq") Long orderItemSeq);

    @Query("SELECT COUNT(r) FROM FactReturn r JOIN FactSalesOrderItem i ON r.orderItemSeq = i.orderItemSeq " +
           "WHERE i.orderId = :orderId AND r.status NOT IN ('완료', '불량')")
    long countActiveByOrderId(@Param("orderId") String orderId);
}
