package com.themountain.api.repository;

import com.themountain.api.entity.FactBudget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FactBudgetRepository extends JpaRepository<FactBudget, Long> {

    @Query("SELECT b.accountId, SUM(b.budgetAmount) FROM FactBudget b WHERE b.fiscalYear = :year GROUP BY b.accountId")
    List<Object[]> aggregateByAccountAndYear(@Param("year") int year);
}
