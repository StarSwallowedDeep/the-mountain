package com.themountain.api.repository;

import com.themountain.api.entity.DimProductColor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DimProductColorRepository extends JpaRepository<DimProductColor, Long> {
}
