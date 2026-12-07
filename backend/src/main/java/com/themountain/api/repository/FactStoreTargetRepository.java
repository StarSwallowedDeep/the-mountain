package com.themountain.api.repository;

import com.themountain.api.entity.FactStoreTarget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FactStoreTargetRepository extends JpaRepository<FactStoreTarget, Long> {
}
