package com.themountain.api.service;

import com.themountain.api.service.support.ResponseNames;

import com.themountain.api.dto.masterdata.DimChannelRequest;
import com.themountain.api.dto.masterdata.DimChannelResponse;
import com.themountain.api.dto.masterdata.DimPricePolicyRequest;
import com.themountain.api.dto.masterdata.DimPricePolicyResponse;
import com.themountain.api.entity.DimChannel;
import com.themountain.api.entity.DimPricePolicy;
import com.themountain.api.repository.DimChannelRepository;
import com.themountain.api.repository.DimPricePolicyRepository;
import com.themountain.api.service.MasterCodeSequenceService;
import com.themountain.api.service.support.MasterCrudSupport;
import com.themountain.api.service.support.MasterReferences;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.themountain.api.service.support.NameUniqueness;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MasterCodeReferenceService {
    private final NameUniqueness nameUniqueness;
    private final DimChannelRepository dimChannelRepository;
    private final DimPricePolicyRepository dimPricePolicyRepository;
    private final MasterCodeSequenceService sequenceService;
    private final MasterReferences refs;

    public Page<DimChannelResponse> listChannels(Pageable pageable) {
        return ResponseNames.fillPage(MasterCrudSupport.page(dimChannelRepository, pageable, DimChannelResponse::from));
    }

    public Optional<DimChannelResponse> getChannel(String id) {
        return ResponseNames.fillOptional(MasterCrudSupport.get(dimChannelRepository, id, DimChannelResponse::from));
    }

    @Transactional
    public DimChannelResponse createChannel(DimChannelRequest request) {
        refs.salesOrg(request.getSalesOrgId());
        nameUniqueness.check(DimChannel.class, "channelName", request.getChannelName(), "channelId", null, "채널");
        return ResponseNames.fillOne(MasterCrudSupport.create(dimChannelRepository, request, DimChannel::new, entity -> { entity.setChannelId(sequenceService.nextCode("SALES_CHANNEL", "CH")); }, DimChannelResponse::from));
    }

    @Transactional
    public Optional<DimChannelResponse> updateChannel(String id, DimChannelRequest request) {
        refs.salesOrg(request.getSalesOrgId());
        nameUniqueness.check(DimChannel.class, "channelName", request.getChannelName(), "channelId", id, "채널");
        return ResponseNames.fillOptional(MasterCrudSupport.update(dimChannelRepository, id, request, DimChannel::new, DimChannel::setChannelId, DimChannelResponse::from));
    }

    @Transactional
    public boolean deleteChannel(String id) {
        return MasterCrudSupport.delete(dimChannelRepository, id);
    }

    public Page<DimPricePolicyResponse> listPricePolicies(Pageable pageable) {
        return MasterCrudSupport.page(dimPricePolicyRepository, pageable, DimPricePolicyResponse::from);
    }

    public Optional<DimPricePolicyResponse> getPricePolicy(Long id) {
        return MasterCrudSupport.get(dimPricePolicyRepository, id, DimPricePolicyResponse::from);
    }

    @Transactional
    public DimPricePolicyResponse createPricePolicy(DimPricePolicyRequest request) {
        return ResponseNames.fillOne(MasterCrudSupport.create(dimPricePolicyRepository, request, DimPricePolicy::new, entity -> { }, DimPricePolicyResponse::from));
    }

    @Transactional
    public Optional<DimPricePolicyResponse> updatePricePolicy(Long id, DimPricePolicyRequest request) {
        return MasterCrudSupport.update(dimPricePolicyRepository, id, request, DimPricePolicy::new, DimPricePolicy::setPolicyId, DimPricePolicyResponse::from);
    }

    @Transactional
    public boolean deletePricePolicy(Long id) {
        return MasterCrudSupport.delete(dimPricePolicyRepository, id);
    }
}
