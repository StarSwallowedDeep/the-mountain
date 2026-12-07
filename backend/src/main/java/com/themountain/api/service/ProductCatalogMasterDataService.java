package com.themountain.api.service;

import com.themountain.api.service.support.ResponseNames;

import com.themountain.api.exception.BusinessRuleException;

import com.themountain.api.dto.masterdata.DimBrandRequest;
import com.themountain.api.dto.masterdata.DimBrandResponse;
import com.themountain.api.dto.masterdata.DimCollectionRequest;
import com.themountain.api.dto.masterdata.DimCollectionResponse;
import com.themountain.api.dto.masterdata.DimMaterialRequest;
import com.themountain.api.dto.masterdata.DimMaterialResponse;
import com.themountain.api.dto.masterdata.DimProductStyleRequest;
import com.themountain.api.dto.masterdata.DimProductStyleResponse;
import com.themountain.api.entity.DimProductStyle;
import com.themountain.api.repository.DimProductStyleRepository;
import com.themountain.api.entity.DimBrand;
import com.themountain.api.entity.DimCollection;
import com.themountain.api.entity.DimMaterial;
import com.themountain.api.repository.DimBrandRepository;
import com.themountain.api.repository.DimCollectionRepository;
import com.themountain.api.repository.DimMaterialRepository;
import com.themountain.api.repository.DimProductMasterRepository;
import com.themountain.api.repository.DimProductRepository;
import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.service.support.MasterCrudSupport;
import com.themountain.api.service.support.MasterReferences;
import com.themountain.api.service.support.ProductReferences;
import java.time.LocalDateTime;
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
public class ProductCatalogMasterDataService {
    private final NameUniqueness nameUniqueness;
    private final DimBrandRepository dimBrandRepository;
    private final DimCollectionRepository dimCollectionRepository;
    private final DimMaterialRepository dimMaterialRepository;
    private final DimProductStyleRepository dimProductStyleRepository;
    private final DimProductMasterRepository dimProductMasterRepository;
    private final DimProductRepository dimProductRepository;
    private final MasterCodeSequenceService sequenceService;
    private final ProductReferences references;
    private final MasterReferences masters;

    public Page<DimProductStyleResponse> listProductStyles(Pageable pageable) {
        return ResponseNames.fillPage(MasterCrudSupport.page(dimProductStyleRepository, pageable, DimProductStyleResponse::from));
    }

    public Optional<DimProductStyleResponse> getProductStyle(String id) {
        return ResponseNames.fillOptional(MasterCrudSupport.get(dimProductStyleRepository, id, DimProductStyleResponse::from));
    }

    @Transactional
    public DimProductStyleResponse createProductStyle(DimProductStyleRequest request) {
        references.productCategory(request.getCategoryId());
        references.brand(request.getBrandId());
        String seasonId = null;
        if (request.getCollectionId() != null) {
            DimCollection collection = dimCollectionRepository.findById(request.getCollectionId())
                    .orElseThrow(() -> BusinessRuleException.badRequest("선택한 컬렉션을 찾을 수 없습니다."));
            seasonId = collection.getSeasonId();
        }
        DimProductStyle entity = new DimProductStyle();
        DtoEntityMapper.copyNonNullProperties(request, entity);
        entity.setStyleCode(sequenceService.nextStyleCode(seasonId));
        LocalDateTime now = LocalDateTime.now();
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        return ResponseNames.fillOne(DimProductStyleResponse.from(dimProductStyleRepository.save(entity)));
    }

    @Transactional
    public Optional<DimProductStyleResponse> updateProductStyle(String id, DimProductStyleRequest request) {
        references.productCategory(request.getCategoryId());
        references.brand(request.getBrandId());
        references.collection(request.getCollectionId());
        Optional<DimProductStyleResponse> updated = ResponseNames.fillOptional(MasterCrudSupport.update(dimProductStyleRepository, id, request, DimProductStyle::new, DimProductStyle::setStyleCode, DimProductStyleResponse::from));
        if (updated.isPresent()) {
            // 브랜드·카테고리는 스타일에 있고 마스터·SKU는 물려받으므로 같은 트랜잭션에서 함께 바꾼다
            LocalDateTime now = LocalDateTime.now();
            dimProductMasterRepository.updateBrandIdByStyleCode(id, request.getBrandId(), now);
            dimProductRepository.updateBrandIdByStyleCode(id, request.getBrandId(), now);
            dimProductMasterRepository.updateCategoryIdByStyleCode(id, request.getCategoryId(), now);
            dimProductRepository.updateCategoryIdByStyleCode(id, request.getCategoryId(), now);
            // 시즌은 컬렉션에서 정해지므로, 컬렉션이 바뀌면 마스터·SKU의 시즌도 같이 바꾼다
            String styleSeason = references.styleSeasonId(id);
            if (styleSeason != null) {
                dimProductMasterRepository.updateSeasonByStyleCode(id, styleSeason, now);
                dimProductRepository.updateSeasonByStyleCode(id, styleSeason, now);
            }
        }
        return updated;
    }

    @Transactional
    public boolean deleteProductStyle(String id) {
        return MasterCrudSupport.delete(dimProductStyleRepository, id);
    }

    public Page<DimBrandResponse> listBrands(Pageable pageable) {
        return ResponseNames.fillPage(MasterCrudSupport.page(dimBrandRepository, pageable, DimBrandResponse::from));
    }

    public Optional<DimBrandResponse> getBrand(Long id) {
        return ResponseNames.fillOptional(MasterCrudSupport.get(dimBrandRepository, id, DimBrandResponse::from));
    }

    @Transactional
    public DimBrandResponse createBrand(DimBrandRequest request) {
        nameUniqueness.check(DimBrand.class, "brandName", request.getBrandName(), "brandId", null, "브랜드");
        validateBrandParent(request.getParentBrandId(), null);
        return ResponseNames.fillOne(MasterCrudSupport.create(dimBrandRepository, request, DimBrand::new, entity -> { }, DimBrandResponse::from));
    }

    @Transactional
    public Optional<DimBrandResponse> updateBrand(Long id, DimBrandRequest request) {
        nameUniqueness.check(DimBrand.class, "brandName", request.getBrandName(), "brandId", id, "브랜드");
        if (dimBrandRepository.existsById(id)) {
            validateBrandParent(request.getParentBrandId(), id);
        }
        return ResponseNames.fillOptional(MasterCrudSupport.update(dimBrandRepository, id, request, DimBrand::new, DimBrand::setBrandId, DimBrandResponse::from));
    }

    @Transactional
    public boolean deleteBrand(Long id) {
        if (dimBrandRepository.existsByParentBrandId(id)) {
            throw BusinessRuleException.badRequest("하위 브랜드가 있어 삭제할 수 없습니다.");
        }
        return MasterCrudSupport.delete(dimBrandRepository, id);
    }

    private void validateBrandParent(Long parentBrandId, Long currentBrandId) {
        if (parentBrandId == null) {
            return;
        }
        if (parentBrandId.equals(currentBrandId)) {
            throw BusinessRuleException.badRequest("자기 자신을 상위 브랜드로 지정할 수 없습니다.");
        }
        references.brand(parentBrandId);
        DimBrand parent = dimBrandRepository.findById(parentBrandId).orElseThrow();
        if (parent.getParentBrandId() != null) {
            throw BusinessRuleException.badRequest("상위 브랜드는 최상위 브랜드여야 합니다. 브랜드는 2단계까지만 만들 수 있습니다.");
        }
        if (currentBrandId != null && dimBrandRepository.existsByParentBrandId(currentBrandId)) {
            throw BusinessRuleException.badRequest("하위 브랜드가 있는 브랜드는 다른 브랜드의 하위로 지정할 수 없습니다.");
        }
    }

    public Page<DimCollectionResponse> listCollections(Pageable pageable) {
        return ResponseNames.fillPage(MasterCrudSupport.page(dimCollectionRepository, pageable, DimCollectionResponse::from));
    }

    public Optional<DimCollectionResponse> getCollection(Long id) {
        return ResponseNames.fillOptional(MasterCrudSupport.get(dimCollectionRepository, id, DimCollectionResponse::from));
    }

    @Transactional
    public DimCollectionResponse createCollection(DimCollectionRequest request) {
        references.season(request.getSeasonId());
        nameUniqueness.check(DimCollection.class, "collectionName", request.getCollectionName(), "collectionId", null, "seasonId", request.getSeasonId(), "컬렉션(같은 시즌)");
        return ResponseNames.fillOne(MasterCrudSupport.create(dimCollectionRepository, request, DimCollection::new, entity -> { }, DimCollectionResponse::from));
    }

    @Transactional
    public Optional<DimCollectionResponse> updateCollection(Long id, DimCollectionRequest request) {
        references.season(request.getSeasonId());
        nameUniqueness.check(DimCollection.class, "collectionName", request.getCollectionName(), "collectionId", id, "seasonId", request.getSeasonId(), "컬렉션(같은 시즌)");
        return ResponseNames.fillOptional(MasterCrudSupport.update(dimCollectionRepository, id, request, DimCollection::new, DimCollection::setCollectionId, DimCollectionResponse::from));
    }

    @Transactional
    public boolean deleteCollection(Long id) {
        return MasterCrudSupport.delete(dimCollectionRepository, id);
    }

    public Page<DimMaterialResponse> listMaterials(Pageable pageable) {
        return ResponseNames.fillPage(MasterCrudSupport.page(dimMaterialRepository, pageable, DimMaterialResponse::from));
    }

    public Optional<DimMaterialResponse> getMaterial(Long id) {
        return ResponseNames.fillOptional(MasterCrudSupport.get(dimMaterialRepository, id, DimMaterialResponse::from));
    }

    @Transactional
    public DimMaterialResponse createMaterial(DimMaterialRequest request) {
        masters.supplier(request.getSupplierId());
        nameUniqueness.check(DimMaterial.class, "materialName", request.getMaterialName(), "materialId", null, "supplierId", request.getSupplierId(), "소재(같은 공급업체)");
        return ResponseNames.fillOne(MasterCrudSupport.create(dimMaterialRepository, request, DimMaterial::new, entity -> { }, DimMaterialResponse::from));
    }

    @Transactional
    public Optional<DimMaterialResponse> updateMaterial(Long id, DimMaterialRequest request) {
        masters.supplier(request.getSupplierId());
        nameUniqueness.check(DimMaterial.class, "materialName", request.getMaterialName(), "materialId", id, "supplierId", request.getSupplierId(), "소재(같은 공급업체)");
        return ResponseNames.fillOptional(MasterCrudSupport.update(dimMaterialRepository, id, request, DimMaterial::new, DimMaterial::setMaterialId, DimMaterialResponse::from));
    }

    @Transactional
    public boolean deleteMaterial(Long id) {
        return MasterCrudSupport.delete(dimMaterialRepository, id);
    }

}
