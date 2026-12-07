package com.themountain.api.repository;

import com.themountain.api.entity.DimProductSize;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DimProductSizeRepository extends JpaRepository<DimProductSize, String> {
}
