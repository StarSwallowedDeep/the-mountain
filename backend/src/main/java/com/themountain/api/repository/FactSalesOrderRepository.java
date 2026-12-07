package com.themountain.api.repository;

import com.themountain.api.entity.FactSalesOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import com.themountain.api.service.support.OrderStatus;

@Repository
public interface FactSalesOrderRepository extends JpaRepository<FactSalesOrder, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM FactSalesOrder o WHERE o.orderId = :orderId")
    Optional<FactSalesOrder> findByOrderIdForUpdate(@Param("orderId") String orderId);

    List<FactSalesOrder> findByCustomerIdOrderByOrderDateDesc(String customerId);

    Optional<FactSalesOrder> findByOrderIdAndGuestEmail(String orderId, String guestEmail);

    List<FactSalesOrder> findByStatusAndUpdatedAtBefore(String status, LocalDateTime threshold);

    // 구매확정 됐지만 판매 실적이 없는 품목(원가 부재로 보류)이 있는 주문. 스케줄러가 보충 기록한다.
    @Query("SELECT DISTINCT o FROM FactSalesOrder o JOIN FactSalesOrderItem i ON i.orderId = o.orderId " +
           "WHERE o.status = '구매확정' AND NOT EXISTS (SELECT 1 FROM FactSales s WHERE s.sourceOrderItemSeq = i.orderItemSeq)")
    List<FactSalesOrder> findConfirmedWithUnrecordedSales();

    // 매출로 보지 않는 상태(취소·반품·교환 진행 중)는 아래 모든 집계가 같은 목록을 쓴다. 부분 반품의 환불액은 따로 합산해 뺀다(net* 메서드).
    @Query("SELECT COALESCE(SUM(o.netAmount), 0) FROM FactSalesOrder o WHERE o.customerId = :customerId AND o.status NOT IN " + OrderStatus.EXCLUDED_FROM_SALES_IN)
    BigDecimal sumNetAmountByCustomerId(@Param("customerId") String customerId);

    @Query("SELECT COALESCE(SUM(r.amount), 0) FROM FactRefund r, FactSalesOrder o WHERE r.orderId = o.orderId AND r.status = 'COMPLETED' AND o.customerId = :customerId AND o.status NOT IN " + OrderStatus.EXCLUDED_FROM_SALES_IN)
    BigDecimal sumRefundsByCustomerId(@Param("customerId") String customerId);

    @Query("SELECT COALESCE(SUM(r.amount), 0) FROM FactRefund r, FactSalesOrder o WHERE r.orderId = o.orderId AND r.status = 'COMPLETED' AND o.orderDate >= :from AND o.orderDate < :to AND o.status NOT IN " + OrderStatus.EXCLUDED_FROM_SALES_IN)
    BigDecimal sumRefundsBetween(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    /** 고객의 실구매액: 매출로 보는 주문의 결제액 합계에서 완료된 환불을 뺀다. */
    default BigDecimal netSpentByCustomerId(String customerId) {
        return sumNetAmountByCustomerId(customerId).subtract(sumRefundsByCustomerId(customerId)).max(BigDecimal.ZERO);
    }

    /** 기간 매출: 같은 기준에 완료된 환불을 뺀다. */
    default BigDecimal netRevenueBetween(LocalDateTime from, LocalDateTime to) {
        return sumNetAmountBetween(from, to).subtract(sumRefundsBetween(from, to)).max(BigDecimal.ZERO);
    }

    /** 고객의 평균 주문 금액(환불 반영). 주문이 없으면 0. */
    default BigDecimal avgNetOrderValueByCustomer(String customerId) {
        long count = countOrdersByCustomer(customerId);
        if (count == 0) return BigDecimal.ZERO;
        return netSpentByCustomerId(customerId).divide(BigDecimal.valueOf(count), 2, java.math.RoundingMode.HALF_UP);
    }

    @Query("SELECT COALESCE(SUM(o.netAmount), 0) FROM FactSalesOrder o WHERE o.orderDate >= :from AND o.orderDate < :to AND o.status NOT IN " + OrderStatus.EXCLUDED_FROM_SALES_IN)
    BigDecimal sumNetAmountBetween(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query("SELECT COUNT(o) FROM FactSalesOrder o WHERE o.orderDate >= :from AND o.orderDate < :to")
    long countOrdersBetween(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    // RFM 집계용
    @Query("SELECT DISTINCT o.customerId FROM FactSalesOrder o WHERE o.customerId != 'GUEST' AND o.status NOT IN " + OrderStatus.EXCLUDED_FROM_SALES_IN)
    List<String> findAllActiveCustomerIds();

    @Query("SELECT MAX(o.orderDate) FROM FactSalesOrder o WHERE o.customerId = :customerId AND o.status NOT IN " + OrderStatus.EXCLUDED_FROM_SALES_IN)
    LocalDateTime findLastOrderDate(@Param("customerId") String customerId);

    @Query("SELECT COUNT(o) FROM FactSalesOrder o WHERE o.customerId = :customerId AND o.status NOT IN " + OrderStatus.EXCLUDED_FROM_SALES_IN)
    long countOrdersByCustomer(@Param("customerId") String customerId);

}
