package com.themountain.api.repository;

import com.themountain.api.entity.FactCampaignTarget;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface FactCampaignTargetRepository extends JpaRepository<FactCampaignTarget, Long> {
    List<FactCampaignTarget> findByCampaignIdAndCustomerIdIn(Long campaignId, Collection<String> customerIds);

    Page<FactCampaignTarget> findByCampaignIdAndCustomerIdContaining(Long campaignId, String customerId, Pageable pageable);
}
