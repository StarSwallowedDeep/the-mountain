package com.themountain.api.repository;

import com.themountain.api.entity.DimFixedAsset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DimFixedAssetRepository extends JpaRepository<DimFixedAsset, String> {
}
