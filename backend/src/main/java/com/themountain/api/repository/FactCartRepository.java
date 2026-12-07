package com.themountain.api.repository;

import com.themountain.api.entity.FactCart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface FactCartRepository extends JpaRepository<FactCart, Long> {

    List<FactCart> findByCustomerIdAndStatus(String customerId, String status);

    /** 주문 시 같은 장바구니가 동시에 두 번 주문되지 않도록 담김 행을 잠그고 읽는다. */
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM FactCart c WHERE c.customerId = :customerId AND c.status = :status")
    List<FactCart> findByCustomerIdAndStatusForUpdate(@Param("customerId") String customerId, @Param("status") String status);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM FactCart c WHERE c.guestId = :guestId AND c.status = :status")
    List<FactCart> findByGuestIdAndStatusForUpdate(@Param("guestId") String guestId, @Param("status") String status);

    List<FactCart> findByGuestIdAndStatus(String guestId, String status);

    Optional<FactCart> findByCustomerIdAndProductIdAndColorAndSizeAndStatus(
            String customerId, String productId, String color, String size, String status);

    Optional<FactCart> findByGuestIdAndProductIdAndColorAndSizeAndStatus(
            String guestId, String productId, String color, String size, String status);

    @Transactional
    @Modifying
    @Query("UPDATE FactCart c SET c.customerId = :customerId, c.guestId = :guestId WHERE c.guestId = :guestId AND c.status = '담김'")
    void mergeGuestCart(@Param("customerId") String customerId, @Param("guestId") String guestId);
}
