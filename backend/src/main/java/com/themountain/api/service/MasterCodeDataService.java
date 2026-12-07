package com.themountain.api.service;

import com.themountain.api.dto.masterdata.DimChannelRequest;
import com.themountain.api.dto.masterdata.DimChannelResponse;
import com.themountain.api.dto.masterdata.DimPricePolicyRequest;
import com.themountain.api.dto.masterdata.DimPricePolicyResponse;
import com.themountain.api.dto.masterdata.DimWarehouseRequest;
import com.themountain.api.dto.masterdata.DimWarehouseResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

/**
 * 마스터 코드 데이터 서비스의 호환성 façade.
 * 실제 업무 처리는 데이터 책임별 서비스에 위임한다.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MasterCodeDataService {
    private final MasterCodeReferenceService referenceService;
    private final MasterCodeWarehouseService warehouseService;

    public Page<DimChannelResponse> listChannels(Pageable pageable) {
        return referenceService.listChannels(pageable);
    }

    public Optional<DimChannelResponse> getChannel(String id) {
        return referenceService.getChannel(id);
    }

    @Transactional
    public DimChannelResponse createChannel(DimChannelRequest request) {
        return referenceService.createChannel(request);
    }

    @Transactional
    public Optional<DimChannelResponse> updateChannel(String id, DimChannelRequest request) {
        return referenceService.updateChannel(id, request);
    }

    @Transactional
    public boolean deleteChannel(String id) {
        return referenceService.deleteChannel(id);
    }

    public Page<DimPricePolicyResponse> listPricePolicies(Pageable pageable) {
        return referenceService.listPricePolicies(pageable);
    }

    public Optional<DimPricePolicyResponse> getPricePolicy(Long id) {
        return referenceService.getPricePolicy(id);
    }

    @Transactional
    public DimPricePolicyResponse createPricePolicy(DimPricePolicyRequest request) {
        return referenceService.createPricePolicy(request);
    }

    @Transactional
    public Optional<DimPricePolicyResponse> updatePricePolicy(Long id, DimPricePolicyRequest request) {
        return referenceService.updatePricePolicy(id, request);
    }

    @Transactional
    public boolean deletePricePolicy(Long id) {
        return referenceService.deletePricePolicy(id);
    }

    public Page<DimWarehouseResponse> listWarehouses(Pageable pageable) {
        return warehouseService.listWarehouses(pageable);
    }

    public Optional<DimWarehouseResponse> getWarehouse(String id) {
        return warehouseService.getWarehouse(id);
    }

    @Transactional
    public DimWarehouseResponse createWarehouse(DimWarehouseRequest request) {
        return warehouseService.createWarehouse(request);
    }

    @Transactional
    public Optional<DimWarehouseResponse> updateWarehouse(String id, DimWarehouseRequest request) {
        return warehouseService.updateWarehouse(id, request);
    }

    @Transactional
    public boolean deleteWarehouse(String id) {
        return warehouseService.deleteWarehouse(id);
    }
}
