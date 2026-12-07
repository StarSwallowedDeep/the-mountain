package com.themountain.api.repository;

import com.themountain.api.entity.DimBrand;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DimBrandRepository extends JpaRepository<DimBrand, Long> {
    boolean existsByParentBrandId(Long parentBrandId);
}
