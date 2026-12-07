package com.themountain.api.repository;

import com.themountain.api.entity.FactDelivery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface FactDeliveryRepository extends JpaRepository<FactDelivery, String> {

    List<FactDelivery> findByStatusAndUpdatedAtBefore(String status, LocalDateTime threshold);

    // 교환 배송(EXCHANGE)이 같은 주문에 생기므로 원 배송(NORMAL)만 단건 조회한다
    Optional<FactDelivery> findByOrderIdAndDeliveryType(String orderId, String deliveryType);
}
