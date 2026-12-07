package com.themountain.api.repository;

import com.themountain.api.entity.FactWebVisit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FactWebVisitRepository extends JpaRepository<FactWebVisit, Long> {
}
