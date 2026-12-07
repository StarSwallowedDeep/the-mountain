package com.themountain.api.repository;

import com.themountain.api.entity.DimHomepageContent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DimHomepageContentRepository extends JpaRepository<DimHomepageContent, String> {
}
