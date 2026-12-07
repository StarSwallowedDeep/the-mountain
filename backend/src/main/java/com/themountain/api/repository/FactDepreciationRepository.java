package com.themountain.api.repository;

import com.themountain.api.entity.FactDepreciation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FactDepreciationRepository extends JpaRepository<FactDepreciation, Long> {
}
