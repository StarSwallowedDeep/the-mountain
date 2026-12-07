package com.themountain.api.repository;

import com.themountain.api.entity.FactDeliveryException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FactDeliveryExceptionRepository extends JpaRepository<FactDeliveryException, Long> {
}
