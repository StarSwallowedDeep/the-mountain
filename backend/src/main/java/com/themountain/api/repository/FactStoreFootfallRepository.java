package com.themountain.api.repository;

import com.themountain.api.entity.FactStoreFootfall;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FactStoreFootfallRepository extends JpaRepository<FactStoreFootfall, Long> {
}
