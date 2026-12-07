package com.themountain.api.repository;

import com.themountain.api.entity.FactWishlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FactWishlistRepository extends JpaRepository<FactWishlist, Long> {

    List<FactWishlist> findByCustomerIdOrderByAddedAtDesc(String customerId);

    Optional<FactWishlist> findByCustomerIdAndProductId(String customerId, String productId);

    boolean existsByCustomerIdAndProductId(String customerId, String productId);
}
