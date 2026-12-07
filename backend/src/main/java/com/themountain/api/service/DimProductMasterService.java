package com.themountain.api.service;

import com.themountain.api.service.support.ResponseNames;

import com.themountain.api.exception.BusinessRuleException;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.dto.masterdata.DimProductMasterRequest;
import com.themountain.api.dto.masterdata.DimProductMasterResponse;
import com.themountain.api.entity.DimProductMaster;
import com.themountain.api.entity.DimProductOption;
import com.themountain.api.repository.DimProductMasterRepository;
import com.themountain.api.repository.DimProductOptionRepository;
import com.themountain.api.repository.DimProductRepository;
import com.themountain.api.service.support.ProductReferences;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.Set;
import java.util.ArrayList;
import java.util.stream.Collectors;
import java.util.LinkedHashSet;
import java.util.Map;
import com.themountain.api.service.support.ReferenceUsageService;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DimProductMasterService {

    private final DimProductMasterRepository masterRepository;
    private final DimProductOptionRepository optionRepository;
    private final DimProductRepository productRepository;
    private final ImageService imageService;
    private final ProductReferences references;
    private final ReferenceUsageService referenceUsageService;

    @jakarta.persistence.PersistenceContext
    private jakarta.persistence.EntityManager entityManager;

    /** 이 이력 중 하나라도 있으면 상품 삭제를 막는다(리소스 이름 기준). */
    private static final Set<String> HISTORY_RESOURCES = Set.of(
            "fact-sales", "fact-sales-order-item", "fact-stock-in", "fact-stock-out", "fact-inventory-transaction",
            "fact-inventory-reservation", "fact-transfer", "fact-stock-adjustment", "fact-production-order",
            "fact-production-plan", "fact-review");
    private static final Map<String, String> HISTORY_LABELS = Map.ofEntries(
            Map.entry("fact-sales", "판매"), Map.entry("fact-sales-order-item", "주문"),
            Map.entry("fact-stock-in", "입고"), Map.entry("fact-stock-out", "출고"),
            Map.entry("fact-inventory-transaction", "재고 원장"), Map.entry("fact-inventory-reservation", "재고 예약"),
            Map.entry("fact-transfer", "재고 이동"), Map.entry("fact-stock-adjustment", "재고 조정"),
            Map.entry("fact-production-order", "생산 주문"), Map.entry("fact-production-plan", "생산 계획"),
            Map.entry("fact-review", "후기"));
    /** 이력이 없으면 상품과 함께 정리하는 부가 데이터(엔티티 이름). */
    private static final List<String> CLEANUP_ENTITIES = List.of("FactCart", "FactWishlist", "FactProductView", "FactCostCalculation");

    @Transactional(readOnly = true)
    public List<DimProductMasterResponse> getAll() {
        return ResponseNames.fillList(masterRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt", "masterProductId")).stream().map(DimProductMasterResponse::from).toList());
    }

    /** 어드민 목록용 페이지 조회(검색어·기간·정렬은 공통 리포지토리가 처리한다) */
    @Transactional(readOnly = true)
    public org.springframework.data.domain.Page<DimProductMasterResponse> getPage(org.springframework.data.domain.Pageable pageable) {
        return ResponseNames.fillPage(masterRepository.findAll(pageable).map(DimProductMasterResponse::from));
    }

    /** 최신 시즌 상품 최신순 (NEW ARRIVALS) */
    @Transactional(readOnly = true)
    public List<DimProductMasterResponse> getNew(int limit) {
        List<String> latestSeasons = masterRepository.findLatestSeason(PageRequest.of(0, 1));
        List<DimProductMaster> result;
        if (latestSeasons.isEmpty()) {
            result = masterRepository.findAllByOrderByCreatedAtDescMasterProductIdDesc(PageRequest.of(0, limit));
        } else {
            String latestSeason = latestSeasons.get(0);
            result = masterRepository.findBySeasonOrderByCreatedAtDescMasterProductIdDesc(latestSeason, PageRequest.of(0, limit));
        }
        return ResponseNames.fillList(result.stream().map(DimProductMasterResponse::from).toList());
    }

    /** 판매량 기준 베스트 상품, 부족하면 최신순으로 채움 (BEST ITEM) */
    @Transactional(readOnly = true)
    public List<DimProductMasterResponse> getBest(int limit) {
        List<DimProductMaster> best = masterRepository.findBestSellers(PageRequest.of(0, limit));
        if (best.size() < limit) {
            Set<String> existingIds = best.stream().map(DimProductMaster::getMasterProductId).collect(Collectors.toSet());
            List<DimProductMaster> fill = masterRepository
                    .findAllByOrderByCreatedAtDescMasterProductIdDesc(PageRequest.of(0, limit * 2))
                    .stream().filter(m -> !existingIds.contains(m.getMasterProductId()))
                    .limit(limit - best.size()).toList();
            List<DimProductMaster> combined = new ArrayList<>(best);
            combined.addAll(fill);
            best = combined;
        }
        return ResponseNames.fillList(best.stream().map(DimProductMasterResponse::from).toList());
    }

    @Transactional(readOnly = true)
    public DimProductMasterResponse getById(String masterProductId) {
        return ResponseNames.fillOne(masterRepository.findById(masterProductId)
                .map(DimProductMasterResponse::from)
                .orElseThrow(() -> BusinessRuleException.badRequest("상품을 찾을 수 없습니다.")));
    }

    @Transactional
    public DimProductMasterResponse create(DimProductMasterRequest request) {
        validateReferences(request);
        DimProductMaster master = new DimProductMaster();
        DtoEntityMapper.copyNonNullProperties(request, master);
        master.setBrandId(references.styleBrandId(request.getStyleCode()));
        master.setCategoryId(references.styleCategoryId(request.getStyleCode()));
        if (masterRepository.existsByStyleCode(master.getStyleCode())) {
            throw BusinessRuleException.badRequest("이미 등록된 스타일 코드입니다.");
        }
        LocalDateTime now = LocalDateTime.now();
        master.setMasterProductId(UUID.randomUUID().toString());
        master.setCreatedAt(now);
        master.setUpdatedAt(now);
        applyDefaultDetails(master);
        return ResponseNames.fillOne(DimProductMasterResponse.from(masterRepository.save(master)));
    }

    @Transactional
    public DimProductMasterResponse update(String masterProductId, DimProductMasterRequest request) {
        validateReferences(request);
        DimProductMaster master = masterRepository.findById(masterProductId)
                .orElseThrow(() -> BusinessRuleException.badRequest("상품을 찾을 수 없습니다."));
        masterRepository.findByStyleCode(request.getStyleCode())
                .filter(existing -> !existing.getMasterProductId().equals(masterProductId))
                .ifPresent(existing -> { throw BusinessRuleException.badRequest("이미 사용 중인 스타일 코드입니다."); });

        master.setStyleCode(request.getStyleCode());
        master.setProductName(request.getProductName());
        master.setCategoryId(references.styleCategoryId(request.getStyleCode()));
        master.setSeason(request.getSeason());
        master.setBrandLine(request.getBrandLine());
        master.setBrandId(references.styleBrandId(request.getStyleCode()));
        master.setImageUrl(request.getImageUrl());
        if (request.getDetailDescription() != null) master.setDetailDescription(request.getDetailDescription());
        if (request.getMaterial() != null) master.setMaterial(request.getMaterial());
        if (request.getManufacturingCountry() != null) master.setManufacturingCountry(request.getManufacturingCountry());
        if (request.getCareMethod() != null) master.setCareMethod(request.getCareMethod());
        master.setUpdatedAt(LocalDateTime.now());
        return ResponseNames.fillOne(DimProductMasterResponse.from(masterRepository.save(master)));
    }

    private void validateReferences(DimProductMasterRequest request) {
        references.style(request.getStyleCode());
        references.season(request.getSeason());
        String styleSeason = references.styleSeasonId(request.getStyleCode());
        if (styleSeason != null && !styleSeason.equals(request.getSeason())) {
            throw BusinessRuleException.badRequest("상품 시즌(" + request.getSeason() + ")은 스타일의 컬렉션 시즌(" + styleSeason + ")과 같아야 합니다.");
        }
    }

    /** 기존 상품 중 상세정보가 NULL인 항목에만 기본값을 등록한다. */
    @Transactional
    public int initializeMissingDetails() {
        List<DimProductMaster> masters = masterRepository.findAll();
        LocalDateTime now = LocalDateTime.now();
        int updated = 0;
        for (DimProductMaster master : masters) {
            boolean changed = false;
            if (master.getDetailDescription() == null) {
                master.setDetailDescription(buildDefaultDescription(master.getProductName(), master.getSeason()));
                changed = true;
            }
            if (master.getMaterial() == null) { master.setMaterial("고어텍스 계열 원단 / 구스다운 충전재"); changed = true; }
            if (master.getManufacturingCountry() == null) { master.setManufacturingCountry("베트남"); changed = true; }
            if (master.getCareMethod() == null) { master.setCareMethod("드라이클리닝 권장"); changed = true; }
            if (changed) { master.setUpdatedAt(now); masterRepository.save(master); updated++; }
        }
        return updated;
    }

    private void applyDefaultDetails(DimProductMaster master) {
        if (master.getDetailDescription() == null || master.getDetailDescription().isBlank())
            master.setDetailDescription(buildDefaultDescription(master.getProductName(), master.getSeason()));
        if (master.getMaterial() == null || master.getMaterial().isBlank()) master.setMaterial("고어텍스 계열 원단 / 구스다운 충전재");
        if (master.getManufacturingCountry() == null || master.getManufacturingCountry().isBlank()) master.setManufacturingCountry("베트남");
        if (master.getCareMethod() == null || master.getCareMethod().isBlank()) master.setCareMethod("드라이클리닝 권장");
    }

    private String buildDefaultDescription(String productName, String season) {
        String name = productName == null ? "상품" : productName.trim();
        String seasonName = season == null ? "" : season.trim();
        return name + getSubjectParticle(name) + " " + seasonName
                + " 시즌 THE MOUNTAIN의 핵심 라인업입니다. "
                + "방수·방한·투습 3박자를 갖춘 소재로 능선 위 급격한 날씨 변화에도 체온과 활동성을 함께 지킵니다.";
    }

    private String getSubjectParticle(String productName) {
        if (productName == null || productName.isBlank()) return "은";
        char lastChar = productName.charAt(productName.length() - 1);
        if (lastChar >= 0xAC00 && lastChar <= 0xD7A3) return (lastChar - 0xAC00) % 28 == 0 ? "는" : "은";
        return "는";
    }

    @Transactional
    public void delete(String masterProductId) {
        DimProductMaster master = masterRepository.findById(masterProductId)
                .orElseThrow(() -> BusinessRuleException.badRequest("상품을 찾을 수 없습니다."));
        List<DimProductOption> options = optionRepository.findByMasterProductId(masterProductId);
        List<String> skuIds = options.stream().map(DimProductOption::getSkuProductId).toList();
        rejectIfHistoryExists(skuIds);
        if (!skuIds.isEmpty()) {
            for (String entityName : CLEANUP_ENTITIES) {
                entityManager.createQuery("delete from " + entityName + " e where e.productId in :ids")
                        .setParameter("ids", skuIds).executeUpdate();
            }
        }
        for (DimProductOption option : options) {
            productRepository.findById(option.getSkuProductId()).ifPresent(sku -> {
                imageService.deleteImageFile(sku.getImageUrl());
                productRepository.delete(sku);
            });
        }
        optionRepository.deleteAll(options);
        masterRepository.delete(master);
    }

    /** 판매·재고·주문 등 이력이 남아 있는 상품은 SKU와 함께 지우면 이력이 사라진 상품을 가리키게 되므로 막는다. */
    private void rejectIfHistoryExists(List<String> skuIds) {
        var skuEntity = referenceUsageService.findEntityByTable("dim_product");
        if (skuEntity.isEmpty()) return;
        Set<String> found = new LinkedHashSet<>();
        for (String skuId : skuIds) {
            referenceUsageService.findUsages(skuEntity.get(), skuId).stream()
                    .filter(u -> HISTORY_RESOURCES.contains(u.resource()))
                    .forEach(u -> found.add(HISTORY_LABELS.getOrDefault(u.resource(), u.resource())));
        }
        if (!found.isEmpty()) {
            throw BusinessRuleException.badRequest("판매·재고·주문 등 이력이 있는 상품은 삭제할 수 없습니다. ("
                    + String.join(", ", found) + ") 판매를 중단하려면 SKU 상태를 '단종'으로 바꿔 주세요.");
        }
    }}
