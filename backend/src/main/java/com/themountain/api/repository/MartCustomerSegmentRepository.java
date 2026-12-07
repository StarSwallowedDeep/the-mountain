package com.themountain.api.repository;

import com.themountain.api.entity.MartCustomerSegment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MartCustomerSegmentRepository extends JpaRepository<MartCustomerSegment, Long> {

    Optional<MartCustomerSegment> findByCustomerId(String customerId);

    List<MartCustomerSegment> findByRfmSegment(String rfmSegment);
}
