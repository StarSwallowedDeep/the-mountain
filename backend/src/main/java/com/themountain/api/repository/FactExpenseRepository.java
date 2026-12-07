package com.themountain.api.repository;

import com.themountain.api.entity.FactExpense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FactExpenseRepository extends JpaRepository<FactExpense, Long> {

    @Query("SELECT e.orgId, e.accountId, SUM(e.amount) FROM FactExpense e WHERE YEAR(e.expenseDate) = :year GROUP BY e.orgId, e.accountId")
    List<Object[]> aggregateByOrgAndAccount(@Param("year") int year);

    @Query("SELECT e.accountId, SUM(e.amount) FROM FactExpense e WHERE YEAR(e.expenseDate) = :year GROUP BY e.accountId")
    List<Object[]> aggregateByAccountAndYear(@Param("year") int year);
}
