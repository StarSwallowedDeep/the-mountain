package com.themountain.api.repository;

import com.themountain.api.entity.DimSeason;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DimSeasonRepository extends JpaRepository<DimSeason, String> {
}
