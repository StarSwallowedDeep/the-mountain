package com.themountain.api.repository;

import com.themountain.api.entity.FactAdPerformance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;

@Repository
public interface FactAdPerformanceRepository extends JpaRepository<FactAdPerformance, Long> {
    boolean existsByCampaignIdAndAdDate(Long campaignId, LocalDate adDate);
}
