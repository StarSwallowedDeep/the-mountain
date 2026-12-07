package com.themountain.api.repository;

import com.themountain.api.entity.HistDormancy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HistDormancyRepository extends JpaRepository<HistDormancy, Long> {
}
