package com.themountain.api.repository;

import com.themountain.api.entity.FactCustomerPoint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FactCustomerPointRepository extends JpaRepository<FactCustomerPoint, Long> {

    @Query("SELECT COALESCE(SUM(p.pointChange), 0) FROM FactCustomerPoint p WHERE p.customerId = :customerId")
    int sumPointByCustomerId(@Param("customerId") String customerId);

    /** 같은 고객에게 같은 사유(주문 번호가 들어 있는)의 포인트 기록이 있는지. 구매확정 적립의 중복 방지에 쓴다. */
    boolean existsByCustomerIdAndReasonContaining(String customerId, String reason);
}
