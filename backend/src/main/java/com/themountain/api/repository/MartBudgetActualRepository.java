package com.themountain.api.repository;

import com.themountain.api.entity.MartBudgetActual;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MartBudgetActualRepository extends JpaRepository<MartBudgetActual, Long> {

    @Modifying
    @Query("DELETE FROM MartBudgetActual m WHERE m.fiscalYear = :year")
    void deleteByFiscalYear(@Param("year") int year);
}
