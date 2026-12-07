package com.themountain.api.repository;

import com.themountain.api.entity.FactCustomerCoupon;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FactCustomerCouponRepository extends JpaRepository<FactCustomerCoupon, Long> {

    List<FactCustomerCoupon> findByCustomerId(String customerId);

    Optional<FactCustomerCoupon> findByCustomerIdAndCouponId(String customerId, Long couponId);

    /** 쿠폰 사용 처리 시 같은 보유 쿠폰의 동시 사용을 막는다. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT cc FROM FactCustomerCoupon cc WHERE cc.customerId = :customerId AND cc.couponId = :couponId")
    Optional<FactCustomerCoupon> findByCustomerIdAndCouponIdForUpdate(@Param("customerId") String customerId,
                                                                      @Param("couponId") Long couponId);
}
