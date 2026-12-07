package com.themountain.api.repository;

import com.themountain.api.entity.FactProductView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FactProductViewRepository extends JpaRepository<FactProductView, Long> {
}
