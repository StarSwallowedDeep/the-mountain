package com.themountain.api.repository;

import com.themountain.api.entity.DimStore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DimStoreRepository extends JpaRepository<DimStore, Long> {
}
