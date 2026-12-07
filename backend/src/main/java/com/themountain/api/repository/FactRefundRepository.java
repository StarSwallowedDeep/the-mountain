package com.themountain.api.repository;

import com.themountain.api.entity.FactRefund;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

@Repository
public interface FactRefundRepository extends JpaRepository<FactRefund, Long> {

    boolean existsByCancelId(Long cancelId);

    boolean existsByReturnId(Long returnId);

    /** 결제 건에서 환불 완료된 금액 합계(없으면 0). */
    @Query("SELECT COALESCE(SUM(r.amount), 0) FROM FactRefund r WHERE r.paymentId = :paymentId AND r.status = 'COMPLETED'")
    BigDecimal sumCompletedAmountByPaymentId(@Param("paymentId") Long paymentId);

    /** 여러 결제 건의 환불 완료 금액 합계 [paymentId, SUM(amount)] (환불이 없는 결제는 행이 없다). */
    @Query("SELECT r.paymentId, SUM(r.amount) FROM FactRefund r WHERE r.paymentId IN :paymentIds AND r.status = 'COMPLETED' GROUP BY r.paymentId")
    List<Object[]> sumCompletedAmountByPaymentIds(@Param("paymentIds") Collection<Long> paymentIds);

    /** 주문에서 환불 완료된 금액 합계(없으면 0). */
    @Query("SELECT COALESCE(SUM(r.amount), 0) FROM FactRefund r WHERE r.orderId = :orderId AND r.status = 'COMPLETED'")
    BigDecimal sumCompletedAmountByOrderId(@Param("orderId") String orderId);
}
