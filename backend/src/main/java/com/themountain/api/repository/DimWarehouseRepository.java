package com.themountain.api.repository;

import com.themountain.api.entity.DimWarehouse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DimWarehouseRepository extends JpaRepository<DimWarehouse, String> {
}
