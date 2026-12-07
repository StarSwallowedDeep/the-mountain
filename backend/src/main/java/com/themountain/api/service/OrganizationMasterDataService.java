package com.themountain.api.service;

import com.themountain.api.service.support.ResponseNames;

import com.themountain.api.dto.masterdata.DimCostCenterRequest;
import com.themountain.api.dto.masterdata.DimCostCenterResponse;
import com.themountain.api.dto.masterdata.DimFactoryRequest;
import com.themountain.api.dto.masterdata.DimFactoryResponse;
import com.themountain.api.dto.masterdata.DimFixedAssetRequest;
import com.themountain.api.dto.masterdata.DimFixedAssetResponse;
import com.themountain.api.dto.masterdata.DimSalesOrgRequest;
import com.themountain.api.dto.masterdata.DimSalesOrgResponse;
import com.themountain.api.dto.masterdata.DimStoreRequest;
import com.themountain.api.dto.masterdata.DimStoreResponse;
import com.themountain.api.dto.masterdata.DimSupplierRequest;
import com.themountain.api.dto.masterdata.DimSupplierResponse;
import com.themountain.api.entity.DimCostCenter;
import com.themountain.api.entity.DimFactory;
import com.themountain.api.entity.DimFixedAsset;
import com.themountain.api.entity.DimSalesOrg;
import com.themountain.api.entity.DimStore;
import com.themountain.api.entity.DimSupplier;
import com.themountain.api.repository.DimCostCenterRepository;
import com.themountain.api.repository.DimFactoryRepository;
import com.themountain.api.repository.DimFixedAssetRepository;
import com.themountain.api.repository.DimSalesOrgRepository;
import com.themountain.api.repository.DimStoreRepository;
import com.themountain.api.repository.DimSupplierRepository;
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
public class OrganizationMasterDataService {
    private final NameUniqueness nameUniqueness;
    private final DimCostCenterRepository dimCostCenterRepository;
    private final DimFactoryRepository dimFactoryRepository;
    private final DimFixedAssetRepository dimFixedAssetRepository;
    private final DimSalesOrgRepository dimSalesOrgRepository;
    private final DimStoreRepository dimStoreRepository;
    private final DimSupplierRepository dimSupplierRepository;
    private final MasterCodeSequenceService sequenceService;
    private final MasterReferences refs;

    public Page<DimCostCenterResponse> listCostCenters(Pageable pageable) {
        return ResponseNames.fillPage(MasterCrudSupport.page(dimCostCenterRepository, pageable, DimCostCenterResponse::from));
    }

    public Optional<DimCostCenterResponse> getCostCenter(String id) {
        return ResponseNames.fillOptional(MasterCrudSupport.get(dimCostCenterRepository, id, DimCostCenterResponse::from));
    }

    @Transactional
    public DimCostCenterResponse createCostCenter(DimCostCenterRequest request) {
        refs.organization(request.getOrgId());
        return ResponseNames.fillOne(MasterCrudSupport.create(dimCostCenterRepository, request, DimCostCenter::new, entity -> entity.setCostCenterId(sequenceService.nextCode("COST_CENTER", "CC")), DimCostCenterResponse::from));
    }

    @Transactional
    public Optional<DimCostCenterResponse> updateCostCenter(String id, DimCostCenterRequest request) {
        refs.organization(request.getOrgId());
        return ResponseNames.fillOptional(MasterCrudSupport.update(dimCostCenterRepository, id, request, DimCostCenter::new, DimCostCenter::setCostCenterId, DimCostCenterResponse::from));
    }

    @Transactional
    public boolean deleteCostCenter(String id) {
        return MasterCrudSupport.delete(dimCostCenterRepository, id);
    }

    public Page<DimFactoryResponse> listFactories(Pageable pageable) {
        return MasterCrudSupport.page(dimFactoryRepository, pageable, DimFactoryResponse::from);
    }

    public Optional<DimFactoryResponse> getFactory(Long id) {
        return MasterCrudSupport.get(dimFactoryRepository, id, DimFactoryResponse::from);
    }

    @Transactional
    public DimFactoryResponse createFactory(DimFactoryRequest request) {
        return MasterCrudSupport.create(dimFactoryRepository, request, DimFactory::new, entity -> { }, DimFactoryResponse::from);
    }

    @Transactional
    public Optional<DimFactoryResponse> updateFactory(Long id, DimFactoryRequest request) {
        return MasterCrudSupport.update(dimFactoryRepository, id, request, DimFactory::new, DimFactory::setFactoryId, DimFactoryResponse::from);
    }

    @Transactional
    public boolean deleteFactory(Long id) {
        return MasterCrudSupport.delete(dimFactoryRepository, id);
    }

    public Page<DimFixedAssetResponse> listFixedAssets(Pageable pageable) {
        return ResponseNames.fillPage(MasterCrudSupport.page(dimFixedAssetRepository, pageable, DimFixedAssetResponse::from));
    }

    public Optional<DimFixedAssetResponse> getFixedAsset(String id) {
        return ResponseNames.fillOptional(MasterCrudSupport.get(dimFixedAssetRepository, id, DimFixedAssetResponse::from));
    }

    @Transactional
    public DimFixedAssetResponse createFixedAsset(DimFixedAssetRequest request) {
        refs.organization(request.getOrgId());
        return ResponseNames.fillOne(MasterCrudSupport.create(dimFixedAssetRepository, request, DimFixedAsset::new, entity -> entity.setAssetId(sequenceService.nextCode("FIXED_ASSET", "FA")), DimFixedAssetResponse::from));
    }

    @Transactional
    public Optional<DimFixedAssetResponse> updateFixedAsset(String id, DimFixedAssetRequest request) {
        refs.organization(request.getOrgId());
        return ResponseNames.fillOptional(MasterCrudSupport.update(dimFixedAssetRepository, id, request, DimFixedAsset::new, DimFixedAsset::setAssetId, DimFixedAssetResponse::from));
    }

    @Transactional
    public boolean deleteFixedAsset(String id) {
        return MasterCrudSupport.delete(dimFixedAssetRepository, id);
    }

    public Page<DimSalesOrgResponse> listSalesOrgs(Pageable pageable) {
        return ResponseNames.fillPage(MasterCrudSupport.page(dimSalesOrgRepository, pageable, DimSalesOrgResponse::from));
    }

    public Optional<DimSalesOrgResponse> getSalesOrg(Long id) {
        return ResponseNames.fillOptional(MasterCrudSupport.get(dimSalesOrgRepository, id, DimSalesOrgResponse::from));
    }

    @Transactional
    public DimSalesOrgResponse createSalesOrg(DimSalesOrgRequest request) {
        refs.organization(request.getOrgId());
        refs.employee(request.getManagerEmployeeId());
        return ResponseNames.fillOne(MasterCrudSupport.create(dimSalesOrgRepository, request, DimSalesOrg::new, entity -> { }, DimSalesOrgResponse::from));
    }

    @Transactional
    public Optional<DimSalesOrgResponse> updateSalesOrg(Long id, DimSalesOrgRequest request) {
        refs.organization(request.getOrgId());
        refs.employee(request.getManagerEmployeeId());
        return ResponseNames.fillOptional(MasterCrudSupport.update(dimSalesOrgRepository, id, request, DimSalesOrg::new, DimSalesOrg::setSalesOrgId, DimSalesOrgResponse::from));
    }

    @Transactional
    public boolean deleteSalesOrg(Long id) {
        return MasterCrudSupport.delete(dimSalesOrgRepository, id);
    }

    public Page<DimStoreResponse> listStores(Pageable pageable) {
        return ResponseNames.fillPage(MasterCrudSupport.page(dimStoreRepository, pageable, DimStoreResponse::from));
    }

    public Optional<DimStoreResponse> getStore(Long id) {
        return ResponseNames.fillOptional(MasterCrudSupport.get(dimStoreRepository, id, DimStoreResponse::from));
    }

    @Transactional
    public DimStoreResponse createStore(DimStoreRequest request) {
        refs.channel(request.getChannelId());
        nameUniqueness.check(DimStore.class, "storeName", request.getStoreName(), "storeId", null, "channelId", request.getChannelId(), "매장");
        return ResponseNames.fillOne(MasterCrudSupport.create(dimStoreRepository, request, DimStore::new, entity -> { }, DimStoreResponse::from));
    }

    @Transactional
    public Optional<DimStoreResponse> updateStore(Long id, DimStoreRequest request) {
        refs.channel(request.getChannelId());
        nameUniqueness.check(DimStore.class, "storeName", request.getStoreName(), "storeId", id, "channelId", request.getChannelId(), "매장");
        return ResponseNames.fillOptional(MasterCrudSupport.update(dimStoreRepository, id, request, DimStore::new, DimStore::setStoreId, DimStoreResponse::from));
    }

    @Transactional
    public boolean deleteStore(Long id) {
        return MasterCrudSupport.delete(dimStoreRepository, id);
    }

    public Page<DimSupplierResponse> listSuppliers(Pageable pageable) {
        return MasterCrudSupport.page(dimSupplierRepository, pageable, DimSupplierResponse::from);
    }

    public Optional<DimSupplierResponse> getSupplier(Long id) {
        return MasterCrudSupport.get(dimSupplierRepository, id, DimSupplierResponse::from);
    }

    @Transactional
    public DimSupplierResponse createSupplier(DimSupplierRequest request) {
        nameUniqueness.check(DimSupplier.class, "supplierName", request.getSupplierName(), "supplierId", null, "공급업체");
        return MasterCrudSupport.create(dimSupplierRepository, request, DimSupplier::new, entity -> { }, DimSupplierResponse::from);
    }

    @Transactional
    public Optional<DimSupplierResponse> updateSupplier(Long id, DimSupplierRequest request) {
        nameUniqueness.check(DimSupplier.class, "supplierName", request.getSupplierName(), "supplierId", id, "공급업체");
        return MasterCrudSupport.update(dimSupplierRepository, id, request, DimSupplier::new, DimSupplier::setSupplierId, DimSupplierResponse::from);
    }

    @Transactional
    public boolean deleteSupplier(Long id) {
        return MasterCrudSupport.delete(dimSupplierRepository, id);
    }

}
