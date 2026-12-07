package com.themountain.api.service.support;

import com.themountain.api.entity.DimAccount;
import com.themountain.api.entity.DimBrand;
import com.themountain.api.entity.DimCampaign;
import com.themountain.api.entity.DimCategory;
import com.themountain.api.entity.DimChannel;
import com.themountain.api.entity.DimCollection;
import com.themountain.api.entity.DimCostCenter;
import com.themountain.api.entity.DimCoupon;
import com.themountain.api.entity.DimEmployee;
import com.themountain.api.entity.DimEvent;
import com.themountain.api.entity.DimFactory;
import com.themountain.api.entity.DimFixedAsset;
import com.themountain.api.entity.DimJob;
import com.themountain.api.entity.DimMaterial;
import com.themountain.api.entity.DimOrganization;
import com.themountain.api.entity.DimPosition;
import com.themountain.api.entity.DimPricePolicy;
import com.themountain.api.entity.DimPromotion;
import com.themountain.api.repository.DimPromotionRepository;
import com.themountain.api.entity.DimProduct;
import com.themountain.api.entity.DimProductStyle;
import com.themountain.api.entity.DimRecruitChannel;
import com.themountain.api.entity.DimSalesOrg;
import com.themountain.api.entity.DimSeason;
import com.themountain.api.entity.DimStore;
import com.themountain.api.entity.DimSupplier;
import com.themountain.api.entity.DimWarehouse;
import com.themountain.api.entity.FactSalesOrderItem;
import com.themountain.api.repository.DimAccountRepository;
import com.themountain.api.repository.DimBrandRepository;
import com.themountain.api.repository.DimCampaignRepository;
import com.themountain.api.repository.DimCategoryRepository;
import com.themountain.api.repository.DimChannelRepository;
import com.themountain.api.repository.DimCollectionRepository;
import com.themountain.api.repository.DimCostCenterRepository;
import com.themountain.api.repository.DimCouponRepository;
import com.themountain.api.repository.DimEmployeeRepository;
import com.themountain.api.repository.DimEventRepository;
import com.themountain.api.repository.DimFactoryRepository;
import com.themountain.api.repository.DimFixedAssetRepository;
import com.themountain.api.repository.DimJobRepository;
import com.themountain.api.repository.DimMaterialRepository;
import com.themountain.api.repository.DimOrganizationRepository;
import com.themountain.api.repository.DimPositionRepository;
import com.themountain.api.repository.DimPricePolicyRepository;
import com.themountain.api.repository.DimProductRepository;
import com.themountain.api.repository.DimProductStyleRepository;
import com.themountain.api.repository.DimRecruitChannelRepository;
import com.themountain.api.repository.DimSalesOrgRepository;
import com.themountain.api.repository.DimSeasonRepository;
import com.themountain.api.repository.DimStoreRepository;
import com.themountain.api.repository.DimSupplierRepository;
import com.themountain.api.repository.DimWarehouseRepository;
import com.themountain.api.repository.FactSalesOrderItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 목록·상세 응답에 붙일 마스터 이름을 일괄 조회한다.
 * 행마다 조회하지 않고 ID를 모아 findAllById 한 번으로 {ID → 이름} 맵을 만든다.
 * 이름이 없거나 대상이 없으면 맵에 담기지 않아 null이 된다.
 * 고객(customerId)은 개인정보라 이 클래스에서 다루지 않는다.
 */
@Component
@RequiredArgsConstructor
public class MasterNames {
    private final DimOrganizationRepository organizationRepository;
    private final DimSalesOrgRepository salesOrgRepository;
    private final DimPositionRepository positionRepository;
    private final DimJobRepository jobRepository;
    private final DimPromotionRepository promotionRepository;
    private final DimEmployeeRepository employeeRepository;
    private final DimStoreRepository storeRepository;
    private final DimSupplierRepository supplierRepository;
    private final DimMaterialRepository materialRepository;
    private final DimFactoryRepository factoryRepository;
    private final DimBrandRepository brandRepository;
    private final DimCategoryRepository categoryRepository;
    private final DimCampaignRepository campaignRepository;
    private final DimCouponRepository couponRepository;
    private final DimEventRepository eventRepository;
    private final DimCostCenterRepository costCenterRepository;
    private final DimFixedAssetRepository fixedAssetRepository;
    private final DimWarehouseRepository warehouseRepository;
    private final DimRecruitChannelRepository recruitChannelRepository;
    private final DimChannelRepository channelRepository;
    private final DimProductRepository productRepository;
    private final DimAccountRepository accountRepository;
    private final DimSeasonRepository seasonRepository;
    private final DimCollectionRepository collectionRepository;
    private final DimProductStyleRepository styleRepository;
    private final DimPricePolicyRepository pricePolicyRepository;
    private final FactSalesOrderItemRepository orderItemRepository;

    public Map<Long, String> organizations(Collection<Long> ids) {
        return load(ids, organizationRepository::findAllById, DimOrganization::getOrgId, DimOrganization::getOrgName);
    }

    // 영업 조직 ID → 소속 조직명 (DimSalesOrg.orgId → DimOrganization.orgName)
    public Map<Long, String> salesOrganizations(Collection<Long> ids) {
        Set<Long> clean = clean(ids);
        if (clean.isEmpty()) return Map.of();
        Map<Long, Long> orgIdBySalesOrg = new HashMap<>();
        for (DimSalesOrg so : salesOrgRepository.findAllById(clean)) {
            if (so.getSalesOrgId() != null && so.getOrgId() != null) orgIdBySalesOrg.put(so.getSalesOrgId(), so.getOrgId());
        }
        Map<Long, String> orgNames = organizations(orgIdBySalesOrg.values());
        Map<Long, String> result = new HashMap<>();
        orgIdBySalesOrg.forEach((salesOrgId, orgId) -> {
            String name = orgNames.get(orgId);
            if (name != null) result.put(salesOrgId, name);
        });
        return result;
    }

    public Map<Long, String> positions(Collection<Long> ids) {
        return load(ids, positionRepository::findAllById, DimPosition::getPositionId, DimPosition::getPositionName);
    }

    public Map<Long, String> jobs(Collection<Long> ids) {
        return load(ids, jobRepository::findAllById, DimJob::getJobId, DimJob::getJobName);
    }

    public Map<String, String> employees(Collection<String> ids) {
        return load(ids, employeeRepository::findAllById, DimEmployee::getEmployeeId, DimEmployee::getName);
    }

    public Map<Long, String> stores(Collection<Long> ids) {
        return load(ids, storeRepository::findAllById, DimStore::getStoreId, DimStore::getStoreName);
    }

    public Map<Long, String> suppliers(Collection<Long> ids) {
        return load(ids, supplierRepository::findAllById, DimSupplier::getSupplierId, DimSupplier::getSupplierName);
    }

    public Map<Long, String> materials(Collection<Long> ids) {
        return load(ids, materialRepository::findAllById, DimMaterial::getMaterialId, DimMaterial::getMaterialName);
    }

    public Map<Long, String> factories(Collection<Long> ids) {
        return load(ids, factoryRepository::findAllById, DimFactory::getFactoryId, DimFactory::getFactoryName);
    }

    public Map<Long, String> brands(Collection<Long> ids) {
        return load(ids, brandRepository::findAllById, DimBrand::getBrandId, DimBrand::getBrandName);
    }

    public Map<Long, String> categories(Collection<Long> ids) {
        return load(ids, categoryRepository::findAllById, DimCategory::getCategoryId, DimCategory::getCategoryName);
    }

    // "대분류 > 중분류" 경로. 부모가 없으면 자기 이름만 돌려준다.
    public Map<Long, String> categoryPaths(Collection<Long> ids) {
        Set<Long> clean = clean(ids);
        if (clean.isEmpty()) return Map.of();
        Map<Long, DimCategory> self = new HashMap<>();
        for (DimCategory c : categoryRepository.findAllById(clean)) {
            if (c.getCategoryId() != null) self.put(c.getCategoryId(), c);
        }
        Set<Long> parentIds = new HashSet<>();
        for (DimCategory c : self.values()) {
            if (c.getParentCategoryId() != null) parentIds.add(c.getParentCategoryId());
        }
        Map<Long, String> parentNames = categories(parentIds);
        Map<Long, String> result = new HashMap<>();
        for (DimCategory c : self.values()) {
            if (c.getCategoryName() == null) continue;
            String parentName = c.getParentCategoryId() == null ? null : parentNames.get(c.getParentCategoryId());
            result.put(c.getCategoryId(), parentName == null ? c.getCategoryName() : parentName + " > " + c.getCategoryName());
        }
        return result;
    }
    public Map<Long, String> campaigns(Collection<Long> ids) {
        return load(ids, campaignRepository::findAllById, DimCampaign::getCampaignId, DimCampaign::getCampaignName);
    }

    public Map<Long, String> coupons(Collection<Long> ids) {
        return load(ids, couponRepository::findAllById, DimCoupon::getCouponId, DimCoupon::getCouponName);
    }

    public Map<Long, String> events(Collection<Long> ids) {
        return load(ids, eventRepository::findAllById, DimEvent::getEventId, DimEvent::getEventName);
    }

    public Map<Long, String> promotions(Collection<Long> ids) {
        return load(ids, promotionRepository::findAllById, DimPromotion::getPromotionId, DimPromotion::getPromotionName);
    }

    public Map<String, String> costCenters(Collection<String> ids) {
        return load(ids, costCenterRepository::findAllById, DimCostCenter::getCostCenterId, DimCostCenter::getCostCenterName);
    }

    public Map<String, String> fixedAssets(Collection<String> ids) {
        return load(ids, fixedAssetRepository::findAllById, DimFixedAsset::getAssetId, DimFixedAsset::getAssetName);
    }

    public Map<String, String> warehouses(Collection<String> ids) {
        return load(ids, warehouseRepository::findAllById, DimWarehouse::getWarehouseId, DimWarehouse::getWarehouseName);
    }

    // 채용 채널(dim_recruit_channel)
    public Map<String, String> recruitChannels(Collection<String> ids) {
        return load(ids, recruitChannelRepository::findAllById, DimRecruitChannel::getChannelId, DimRecruitChannel::getChannelName);
    }

    // 판매 채널(dim_channel)
    public Map<String, String> channels(Collection<String> ids) {
        return load(ids, channelRepository::findAllById, DimChannel::getChannelId, DimChannel::getChannelName);
    }

    public Map<String, String> products(Collection<String> ids) {
        return load(ids, productRepository::findAllById, DimProduct::getProductId, DimProduct::getProductName);
    }

    public Map<String, String> productColors(Collection<String> ids) {
        return load(ids, productRepository::findAllById, DimProduct::getProductId, DimProduct::getColor);
    }

    public Map<String, String> productSizes(Collection<String> ids) {
        return load(ids, productRepository::findAllById, DimProduct::getProductId, DimProduct::getSize);
    }

    // 상품(SKU) ID → 현재 브랜드 이름. 상품과 브랜드를 각각 한 번씩 묶어 조회한다.
    public Map<String, String> productBrandNames(Collection<String> productIds) {
        Set<String> clean = clean(productIds);
        if (clean.isEmpty()) return Map.of();
        Map<String, Long> brandIdByProduct = new HashMap<>();
        for (DimProduct product : productRepository.findAllById(clean)) {
            if (product.getBrandId() != null) brandIdByProduct.put(product.getProductId(), product.getBrandId());
        }
        Map<Long, String> brandNames = brands(brandIdByProduct.values());
        Map<String, String> result = new HashMap<>();
        brandIdByProduct.forEach((productId, brandId) -> {
            String name = brandNames.get(brandId);
            if (name != null) result.put(productId, name);
        });
        return result;
    }

    public Map<String, String> accounts(Collection<String> ids) {
        return load(ids, accountRepository::findAllById, DimAccount::getAccountId, DimAccount::getAccountName);
    }

    public Map<String, String> seasons(Collection<String> ids) {
        return load(ids, seasonRepository::findAllById, DimSeason::getSeasonId, DimSeason::getSeasonName);
    }

    public Map<String, String> styles(Collection<String> ids) {
        return load(ids, styleRepository::findAllById, DimProductStyle::getStyleCode, DimProductStyle::getStyleName);
    }

    public Map<Long, String> collections(Collection<Long> ids) {
        return load(ids, collectionRepository::findAllById, DimCollection::getCollectionId, DimCollection::getCollectionName);
    }

    public Map<Long, String> pricePolicies(Collection<Long> ids) {
        return load(ids, pricePolicyRepository::findAllById, DimPricePolicy::getPolicyId, DimPricePolicy::getPolicyName);
    }

    public Map<String, String> claimReasons(Collection<String> ids) {
        return ClaimReasonCodes.NAMES;
    }

    // 주문 품목 순번 → 그 품목의 상품명(주문 시점에 저장된 이름)
    public Map<Long, String> orderItemProductNames(Collection<Long> ids) {
        return load(ids, orderItemRepository::findAllById, FactSalesOrderItem::getOrderItemSeq, FactSalesOrderItem::getProductName);
    }

    private static <ID, E> Map<ID, String> load(
            Collection<ID> ids,
            Function<Set<ID>, ? extends Iterable<E>> finder,
            Function<E, ID> idOf,
            Function<E, String> nameOf
    ) {
        Set<ID> clean = clean(ids);
        if (clean.isEmpty()) return Map.of();
        Map<ID, String> result = new HashMap<>();
        for (E entity : finder.apply(clean)) {
            ID id = idOf.apply(entity);
            String name = nameOf.apply(entity);
            if (id != null && name != null) result.put(id, name);
        }
        return result;
    }

    private static <ID> Set<ID> clean(Collection<ID> ids) {
        if (ids == null || ids.isEmpty()) return Set.of();
        return ids.stream().filter(Objects::nonNull).collect(Collectors.toCollection(HashSet::new));
    }
}
