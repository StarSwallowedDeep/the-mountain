package com.themountain.api.repository;

import com.themountain.api.entity.HistProductPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.util.List;

@Repository
public interface HistProductPriceRepository extends JpaRepository<HistProductPrice, Long> {

    List<HistProductPrice> findByProductId(String productId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM HistProductPrice p WHERE p.productId = :productId ORDER BY p.effectiveFrom ASC, p.priceHistId ASC")
    List<HistProductPrice> findAllByProductIdForUpdate(@Param("productId") String productId);
}
