package com.themountain.api.repository;

import com.themountain.api.entity.FactReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FactReviewRepository extends JpaRepository<FactReview, Long> {

    List<FactReview> findByProductIdOrderByCreatedDateDesc(String productId);

    List<FactReview> findByCustomerIdOrderByCreatedDateDesc(String customerId);

    boolean existsByCustomerIdAndProductId(String customerId, String productId);
}
