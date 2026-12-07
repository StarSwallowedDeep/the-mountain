package com.themountain.api.repository;

import com.themountain.api.entity.DimCampaign;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DimCampaignRepository extends JpaRepository<DimCampaign, Long> {
}
