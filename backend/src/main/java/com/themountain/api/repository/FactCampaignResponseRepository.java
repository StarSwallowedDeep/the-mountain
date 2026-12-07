package com.themountain.api.repository;

import com.themountain.api.entity.FactCampaignResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Repository
public interface FactCampaignResponseRepository extends JpaRepository<FactCampaignResponse, Long> {
    List<FactCampaignResponse> findByCampaignIdAndResponseTypeAndResponseDateAndCustomerIdIn(
            Long campaignId, String responseType, LocalDateTime responseDate, Collection<String> customerIds);
}
