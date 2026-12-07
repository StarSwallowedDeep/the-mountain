package com.themountain.api.repository;

import com.themountain.api.entity.MartProfitLoss;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MartProfitLossRepository extends JpaRepository<MartProfitLoss, Long> {

    @Modifying
    @Query("DELETE FROM MartProfitLoss m WHERE m.yearMonth = :yearMonth")
    void deleteByYearMonth(@Param("yearMonth") String yearMonth);

    Page<MartProfitLoss> findByYearMonth(String yearMonth, Pageable pageable);

    Page<MartProfitLoss> findByOrgId(Long orgId, Pageable pageable);

    Page<MartProfitLoss> findByYearMonthAndOrgId(String yearMonth, Long orgId, Pageable pageable);
}
