package com.themountain.api.repository;

import com.themountain.api.entity.DimPosition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DimPositionRepository extends JpaRepository<DimPosition, Long> {
}
