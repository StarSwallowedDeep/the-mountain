package com.themountain.api.repository;

import com.themountain.api.entity.FactDeliveryTracking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FactDeliveryTrackingRepository extends JpaRepository<FactDeliveryTracking, Long> {
    boolean existsByDeliveryIdAndStatus(String deliveryId, String status);
}
