package com.themountain.api.repository;

import com.themountain.api.entity.FactStoreExpense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FactStoreExpenseRepository extends JpaRepository<FactStoreExpense, Long> {
}
