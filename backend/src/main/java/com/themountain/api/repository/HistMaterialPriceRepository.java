package com.themountain.api.repository;

import com.themountain.api.entity.HistMaterialPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HistMaterialPriceRepository extends JpaRepository<HistMaterialPrice, Long> {
}
