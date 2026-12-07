package com.themountain.api.repository;

import com.themountain.api.entity.MartBudgetVsActual;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MartBudgetVsActualRepository extends JpaRepository<MartBudgetVsActual, Long> {

    @Modifying
    @Query("DELETE FROM MartBudgetVsActual m WHERE m.fiscalYear = :year")
    void deleteByFiscalYear(@Param("year") int year);
}
