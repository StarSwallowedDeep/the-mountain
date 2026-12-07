package com.themountain.api.repository;

import com.themountain.api.entity.DimFactory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DimFactoryRepository extends JpaRepository<DimFactory, Long> {
}
