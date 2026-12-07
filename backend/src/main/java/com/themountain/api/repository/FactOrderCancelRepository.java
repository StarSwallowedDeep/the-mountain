package com.themountain.api.repository;

import com.themountain.api.entity.FactOrderCancel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FactOrderCancelRepository extends JpaRepository<FactOrderCancel, Long> {

    Optional<FactOrderCancel> findByOrderId(String orderId);
}
