package com.themountain.api.repository;

import com.themountain.api.entity.DimProductStyle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DimProductStyleRepository extends JpaRepository<DimProductStyle, String> {
}
