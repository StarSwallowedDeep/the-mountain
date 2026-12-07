package com.themountain.api.service;

import com.themountain.api.dto.promotion.DimPromotionProductRequest;
import com.themountain.api.dto.promotion.DimPromotionProductResponse;
import com.themountain.api.dto.promotion.DimPromotionRequest;
import com.themountain.api.entity.DimProductMaster;
import com.themountain.api.entity.DimPromotion;
import com.themountain.api.entity.DimPromotionProduct;
import com.themountain.api.repository.DimProductMasterRepository;
import com.themountain.api.repository.DimPromotionProductRepository;
import com.themountain.api.repository.DimPromotionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.themountain.api.exception.BusinessRuleException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static com.themountain.api.service.PromotionService.BUSINESS_TIME_ZONE;
import static com.themountain.api.service.PromotionService.FIXED_PRICE;

/**
 * 프로모션 대상 상품의 연결 및 가격 응답 구성을 담당한다.
 * 프로모션 마스터의 등록·수정·삭제 흐름은 PromotionService가 담당한다.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PromotionProductManagementService {

    private final DimPromotionRepository promotionRepository;
    private final DimPromotionProductRepository promotionProductRepository;
    private final DimProductMasterRepository productMasterRepository;
    private final ProductMasterPriceService productMasterPriceService;
    private final PromotionPricingCalculator pricingCalculator;

    /** 프로모션에 등록된 상품 조회 */
    public List<DimPromotionProductResponse> getPromotionProducts(
            Long promotionId
    ) {
        findPromotion(promotionId);

        return promotionProductRepository
                .findByPromotionIdOrderByCreatedAtDesc(promotionId)
                .stream()
                .map(this::toPromotionProductResponse)
                .toList();
    }

    /** 프로모션 대상 상품 등록 */
    @Transactional
    public DimPromotionProductResponse addProduct(
            Long promotionId,
            DimPromotionProductRequest request
    ) {
        DimPromotion promotion = findPromotion(promotionId);

        validatePromotionProductRequest(promotion, request);

        String masterProductId =
                request.getMasterProductId().trim();

        DimProductMaster master =
                productMasterRepository.findById(masterProductId)
                        .orElseThrow(() -> new BusinessRuleException(
                                HttpStatus.BAD_REQUEST,
                                "상품 마스터를 찾을 수 없습니다. SKU ID가 아닌 master_product_id를 사용하세요."
                        ));

        if (promotionProductRepository
                .existsByPromotionIdAndMasterProductId(
                        promotionId,
                        masterProductId
                )) {
            throw new BusinessRuleException(
                    HttpStatus.CONFLICT,
                    "이미 해당 프로모션에 등록된 상품입니다."
            );
        }

        BigDecimal regularPrice =
                productMasterPriceService
                        .findCurrentPriceByMasterProductId(masterProductId)
                        .orElseThrow(() -> new BusinessRuleException(
                                HttpStatus.CONFLICT,
                                "현재 정상 판매 가격이 없습니다. 가격 이력을 먼저 등록하세요."
                        ));

        if ("Y".equalsIgnoreCase(promotion.getIsActive())) {
            validateNoOverlappingPromotion(
                    masterProductId,
                    promotionId,
                    promotion.getStartDate(),
                    promotion.getEndDate()
            );
        }

        DimPromotionProduct promotionProduct =
                new DimPromotionProduct();

        promotionProduct.setPromotionId(promotionId);
        promotionProduct.setMasterProductId(masterProductId);

        if (FIXED_PRICE.equals(promotion.getPromotionType())) {

            BigDecimal salePrice =
                    pricingCalculator.normalizeWon(request.getSalePrice());

            if (salePrice.compareTo(regularPrice) >= 0) {
                throw new BusinessRuleException(
                        HttpStatus.BAD_REQUEST,
                        "행사 판매 가격은 정상 판매 가격보다 낮아야 합니다."
                );
            }

            promotionProduct.setSalePrice(salePrice);

        } else {

            promotionProduct.setSalePrice(null);

            pricingCalculator.calculatePercentageSalePrice(
                    regularPrice,
                    promotion.getDiscountRate()
            );
        }

        LocalDateTime now =
                LocalDateTime.now(BUSINESS_TIME_ZONE);

        promotionProduct.setCreatedAt(now);
        promotionProduct.setUpdatedAt(now);

        return toPromotionProductResponse(
                promotionProductRepository.save(promotionProduct)
        );
    }

    /** 프로모션 대상 상품 제거 */
    @Transactional
    public void removeProduct(
            Long promotionId,
            String masterProductId
    ) {
        findPromotion(promotionId);

        DimPromotionProduct product =
                promotionProductRepository
                        .findByPromotionIdAndMasterProductId(
                                promotionId,
                                masterProductId
                        )
                        .orElseThrow(() -> new BusinessRuleException(
                                HttpStatus.NOT_FOUND,
                                "프로모션에 등록된 상품을 찾을 수 없습니다."
                        ));

        promotionProductRepository.delete(product);
    }

    /** 프로모션 수정 시 연결 상품 및 기간 중복 규칙을 검증한다. */
    public void validatePromotionUpdate(
            Long promotionId,
            DimPromotion promotion,
            DimPromotionRequest request
    ) {
        List<DimPromotionProduct> linkedProducts =
                promotionProductRepository
                        .findByPromotionIdOrderByCreatedAtDesc(promotionId);

        if (!promotion.getPromotionType().equals(request.getPromotionType())
                && !linkedProducts.isEmpty()) {
            throw new BusinessRuleException(
                    HttpStatus.CONFLICT,
                    "상품이 등록된 프로모션의 할인 방식은 변경할 수 없습니다. 새 프로모션을 등록해주세요."
            );
        }

        String requestedActive = request.getIsActive();

        if ("Y".equals(requestedActive)) {
            for (DimPromotionProduct product : linkedProducts) {
                validateNoOverlappingPromotion(
                        product.getMasterProductId(),
                        promotionId,
                        request.getStartDate(),
                        request.getEndDate()
                );
            }
        }
    }

    /** 프로모션 삭제 전에 연결된 상품을 기존 조회 순서대로 모두 제거한다. */
    @Transactional
    public void deleteLinkedProducts(Long promotionId) {
        List<DimPromotionProduct> products =
                promotionProductRepository
                        .findByPromotionIdOrderByCreatedAtDesc(promotionId);
        promotionProductRepository.deleteAll(products);
    }

    private DimPromotion findPromotion(Long promotionId) {
        return promotionRepository.findById(promotionId)
                .orElseThrow(() -> new BusinessRuleException(
                        HttpStatus.NOT_FOUND,
                        "프로모션을 찾을 수 없습니다."
                ));
    }

    private void validatePromotionProductRequest(
            DimPromotion promotion,
            DimPromotionProductRequest request
    ) {
        if (request == null
                || request.getMasterProductId() == null
                || request.getMasterProductId().isBlank()) {

            throw new BusinessRuleException(
                    HttpStatus.BAD_REQUEST,
                    "상품 마스터 ID는 필수입니다."
            );
        }

        if (FIXED_PRICE.equals(promotion.getPromotionType())) {

            if (request.getSalePrice() == null
                    || request.getSalePrice()
                            .compareTo(BigDecimal.ZERO) <= 0) {

                throw new BusinessRuleException(
                        HttpStatus.BAD_REQUEST,
                        "상품별 행사 판매 가격을 입력해주세요."
                );
            }

            pricingCalculator.normalizeWon(request.getSalePrice());

        } else if (request.getSalePrice() != null) {

            throw new BusinessRuleException(
                    HttpStatus.BAD_REQUEST,
                    "일괄 할인율 방식에서는 상품별 행사 가격을 입력하지 않습니다."
            );
        }
    }

    private void validateNoOverlappingPromotion(
            String masterProductId,
            Long currentPromotionId,
            LocalDate newStart,
            LocalDate newEnd
    ) {
        List<DimPromotionProduct> existingLinks =
                promotionProductRepository
                        .findByMasterProductId(masterProductId);

        for (DimPromotionProduct link : existingLinks) {

            if (currentPromotionId.equals(link.getPromotionId())) {
                continue;
            }

            promotionRepository.findById(link.getPromotionId())
                    .ifPresent(existing -> {

                        if (!"Y".equalsIgnoreCase(existing.getIsActive())) {
                            return;
                        }

                        boolean overlaps =
                                !newStart.isAfter(existing.getEndDate())
                                && !existing.getStartDate().isAfter(newEnd);

                        if (overlaps) {
                            throw new BusinessRuleException(
                                    HttpStatus.CONFLICT,
                                    "동일 상품에 행사 기간이 겹치는 다른 프로모션이 있습니다."
                            );
                        }
                    });
        }
    }

    private DimPromotionProductResponse toPromotionProductResponse(
            DimPromotionProduct promotionProduct
    ) {
        DimPromotion promotion =
                findPromotion(promotionProduct.getPromotionId());

        DimProductMaster master =
                productMasterRepository
                        .findById(promotionProduct.getMasterProductId())
                        .orElseThrow(() -> new BusinessRuleException(
                                HttpStatus.NOT_FOUND,
                                "프로모션 대상 상품 마스터를 찾을 수 없습니다."
                        ));

        BigDecimal regularPrice =
                productMasterPriceService
                        .findCurrentPriceByMasterProductId(
                                master.getMasterProductId()
                        )
                        .orElse(null);

        BigDecimal salePrice = null;
        BigDecimal discountRate = null;

        if (FIXED_PRICE.equals(promotion.getPromotionType())) {

            salePrice = promotionProduct.getSalePrice();

            if (regularPrice != null && salePrice != null
                    && salePrice.compareTo(regularPrice) < 0) {
                discountRate = pricingCalculator.calculateDiscountRate(
                        regularPrice,
                        salePrice
                );
            }

        } else if (regularPrice != null) {

            discountRate = promotion.getDiscountRate();

            if (discountRate != null) {
                salePrice = pricingCalculator.calculatePercentageSalePrice(
                        regularPrice,
                        discountRate
                );
            }
        }

        DimPromotionProductResponse response =
                new DimPromotionProductResponse();

        response.setPromotionProductId(
                promotionProduct.getPromotionProductId()
        );

        response.setPromotionId(
                promotionProduct.getPromotionId()
        );

        response.setMasterProductId(
                master.getMasterProductId()
        );

        response.setProductName(master.getProductName());
        response.setStyleCode(master.getStyleCode());
        response.setImageUrl(master.getImageUrl());
        response.setRegularPrice(regularPrice);
        response.setSalePrice(salePrice);
        response.setDiscountRate(discountRate);
        response.setPromotionType(promotion.getPromotionType());
        response.setCreatedAt(promotionProduct.getCreatedAt());
        response.setUpdatedAt(promotionProduct.getUpdatedAt());

        return response;
    }

}
