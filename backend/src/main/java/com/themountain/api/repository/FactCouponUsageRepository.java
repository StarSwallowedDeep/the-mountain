package com.themountain.api.repository;

import com.themountain.api.entity.FactCouponUsage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FactCouponUsageRepository extends JpaRepository<FactCouponUsage, Long> {

    List<FactCouponUsage> findByOrderId(String orderId);
}
