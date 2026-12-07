package com.themountain.api.repository;

import com.themountain.api.entity.DimSupplier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DimSupplierRepository extends JpaRepository<DimSupplier, Long> {
}
