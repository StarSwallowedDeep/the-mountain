package com.themountain.api.repository;

import com.themountain.api.entity.DimCollection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DimCollectionRepository extends JpaRepository<DimCollection, Long> {
}
