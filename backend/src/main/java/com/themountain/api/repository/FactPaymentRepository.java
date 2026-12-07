package com.themountain.api.repository;

import com.themountain.api.entity.FactPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FactPaymentRepository extends JpaRepository<FactPayment, Long> {

    List<FactPayment> findByOrderId(String orderId);
}
