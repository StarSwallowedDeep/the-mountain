package com.themountain.api.repository;

import com.themountain.api.entity.FactCashTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FactCashTransactionRepository extends JpaRepository<FactCashTransaction, Long> {
}
