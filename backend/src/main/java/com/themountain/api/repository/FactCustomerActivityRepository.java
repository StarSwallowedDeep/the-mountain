package com.themountain.api.repository;

import com.themountain.api.entity.FactCustomerActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FactCustomerActivityRepository extends JpaRepository<FactCustomerActivity, Long> {
}
