package com.themountain.api.repository;

import com.themountain.api.entity.MartEventSales;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MartEventSalesRepository extends JpaRepository<MartEventSales, Long> {

    @Modifying
    @Query("DELETE FROM MartEventSales m WHERE m.eventId = :eventId")
    void deleteByEventId(@Param("eventId") Long eventId);
}
