package com.themountain.api.repository;

import com.themountain.api.entity.MartStoreSales;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public interface MartStoreSalesRepository extends JpaRepository<MartStoreSales, Long> {

    @Modifying
    @Query("DELETE FROM MartStoreSales m WHERE m.saleDate = :saleDate")
    void deleteBySaleDate(@Param("saleDate") LocalDate saleDate);
}
