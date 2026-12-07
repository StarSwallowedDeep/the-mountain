package com.themountain.api.service;

import com.themountain.api.entity.DimPromotion;
import com.themountain.api.entity.DimPromotionProduct;
import com.themountain.api.repository.DimPromotionProductRepository;
import com.themountain.api.repository.DimPromotionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.themountain.api.exception.BusinessRuleException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** 활성 프로모션을 판별하고 상품 마스터 기준 최종 판매가격을 반환한다. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PromotionSellingPriceService {

    private final DimPromotionRepository promotionRepository;
    private final DimPromotionProductRepository promotionProductRepository;
    private final PromotionPricingCalculator pricingCalculator;

    public BigDecimal getCurrentSellingPrice(
            String masterProductId,
            BigDecimal regularPrice
    ) {
        return getSellingPriceOn(
                masterProductId,
                regularPrice,
                LocalDate.now(PromotionService.BUSINESS_TIME_ZONE)
        );
    }

    /** 지정한 날짜에 진행 중인 프로모션 기준 최종 판매가격 */
    public BigDecimal getSellingPriceOn(
            String masterProductId,
            BigDecimal regularPrice,
            LocalDate today
    ) {
        if (masterProductId == null || masterProductId.isBlank()) {
            throw new BusinessRuleException(
                    HttpStatus.BAD_REQUEST,
                    "상품 마스터 ID가 필요합니다."
            );
        }

        if (regularPrice == null || regularPrice.signum() <= 0) {
            throw new BusinessRuleException(
                    HttpStatus.CONFLICT,
                    "현재 정상 판매가격이 없습니다."
            );
        }

        List<DimPromotionProduct> linkedProducts =
                promotionProductRepository.findByMasterProductId(
                        masterProductId
                );

        DimPromotion activePromotion = null;
        DimPromotionProduct activeProduct = null;

        for (DimPromotionProduct linkedProduct : linkedProducts) {

            DimPromotion promotion =
                    promotionRepository.findById(
                            linkedProduct.getPromotionId()
                    ).orElse(null);

            if (promotion == null) {
                continue;
            }

            if (!"Y".equalsIgnoreCase(promotion.getIsActive())) {
                continue;
            }

            if (promotion.getStartDate() == null
                    || promotion.getEndDate() == null) {
                continue;
            }

            boolean active =
                    !today.isBefore(promotion.getStartDate())
                    && !today.isAfter(promotion.getEndDate());

            if (!active) {
                continue;
            }

            if (activePromotion != null) {
                throw new BusinessRuleException(
                        HttpStatus.CONFLICT,
                        "동일 상품에 적용 가능한 프로모션이 중복되어 있습니다."
                );
            }

            activePromotion = promotion;
            activeProduct = linkedProduct;
        }

        if (activePromotion == null) {
            return regularPrice;
        }

        if (PromotionService.FIXED_PRICE.equals(activePromotion.getPromotionType())) {

            BigDecimal salePrice = activeProduct.getSalePrice();

            if (salePrice == null || salePrice.signum() <= 0) {
                throw new BusinessRuleException(
                        HttpStatus.CONFLICT,
                        "프로모션 행사 가격이 등록되지 않았습니다."
                );
            }

            if (salePrice.compareTo(regularPrice) >= 0) {
                return regularPrice;
            }

            return pricingCalculator.normalizeWon(salePrice);
        }

        if (PromotionService.PERCENTAGE.equals(activePromotion.getPromotionType())) {
            return pricingCalculator.calculatePercentageSalePrice(
                    regularPrice,
                    activePromotion.getDiscountRate()
            );
        }

        return regularPrice;
    }
}
