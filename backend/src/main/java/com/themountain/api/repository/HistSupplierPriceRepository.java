package com.themountain.api.repository;

import com.themountain.api.entity.HistSupplierPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HistSupplierPriceRepository extends JpaRepository<HistSupplierPrice, Long> {
}
