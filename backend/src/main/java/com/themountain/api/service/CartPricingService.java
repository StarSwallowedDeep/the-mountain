package com.themountain.api.service;

import com.themountain.api.dto.promotion.DimPromotionProductResponse;
import com.themountain.api.dto.promotion.DimPromotionResponse;
import com.themountain.api.entity.DimProductOption;
import com.themountain.api.repository.DimProductOptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

/** 장바구니 표시 가격과 프로모션 정보를 조회·계산한다. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CartPricingService {

    private final DimProductOptionRepository optionRepository;
    private final ProductMasterPriceService productMasterPriceService;
    private final PromotionService promotionService;

    public CartPriceInfo findCurrentPriceInfoForSku(
            String skuProductId
    ) {

        CartPriceInfo result = new CartPriceInfo();

        if (skuProductId == null || skuProductId.isBlank()) {
            return result;
        }

        DimProductOption option = optionRepository
                .findBySkuProductId(skuProductId)
                .orElse(null);

        if (option == null ||
                option.getMasterProductId() == null ||
                option.getMasterProductId().isBlank()) {
            return result;
        }

        String masterProductId = option.getMasterProductId();

        Optional<BigDecimal> regularPriceOptional =
                productMasterPriceService
                        .findCurrentPriceByMasterProductId(
                                masterProductId
                        );

        if (regularPriceOptional.isEmpty()) {
            return result;
        }

        BigDecimal regularPrice = regularPriceOptional.get();

        BigDecimal finalPrice =
                promotionService.getCurrentSellingPrice(
                        masterProductId,
                        regularPrice
                );

        result.regularPrice = regularPrice;
        result.finalPrice = finalPrice;

        // 프로모션 할인이 실제 적용된 경우에만
        // 할인율과 프로모션명을 조회한다.
        if (regularPrice.compareTo(finalPrice) > 0) {

            result.discountRate = calculateDiscountRate(
                    regularPrice,
                    finalPrice
            );

            result.promotionName =
                    findCurrentPromotionName(masterProductId);
        }

        return result;
    }

    private String findCurrentPromotionName(
            String masterProductId
    ) {

        List<DimPromotionResponse> promotions =
                promotionService.getPromotions();

        for (DimPromotionResponse promotion : promotions) {

            if (!"ACTIVE".equals(promotion.getStatus())) {
                continue;
            }

            List<DimPromotionProductResponse> products =
                    promotionService.getPromotionProducts(
                            promotion.getPromotionId()
                    );

            boolean containsProduct = products.stream()
                    .anyMatch(product ->
                            masterProductId.equals(
                                    product.getMasterProductId()
                            )
                    );

            if (containsProduct) {
                return promotion.getPromotionName();
            }
        }

        return null;
    }

    private Integer calculateDiscountRate(
            BigDecimal regularPrice,
            BigDecimal finalPrice
    ) {

        if (regularPrice == null ||
                regularPrice.signum() <= 0 ||
                finalPrice == null ||
                finalPrice.compareTo(regularPrice) >= 0) {
            return 0;
        }

        return regularPrice.subtract(finalPrice)
                .multiply(new BigDecimal("100"))
                .divide(
                        regularPrice,
                        0,
                        RoundingMode.HALF_UP
                )
                .intValueExact();
    }
}
