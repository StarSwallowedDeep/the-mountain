package com.themountain.api.service;

import com.themountain.api.entity.DimProductOption;
import com.themountain.api.entity.FactCart;
import com.themountain.api.repository.DimProductOptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.themountain.api.exception.BusinessRuleException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** 주문 시점의 SKU 재고 요구량과 정상가·최종 판매가격을 준비한다. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderPricingService {

    private final DimProductOptionRepository optionRepository;
    private final ProductMasterPriceService productMasterPriceService;
    private final PromotionService promotionService;

    @Transactional
    public OrderPricingResult prepareOrderPricing(List<FactCart> cartItems) {
        Map<String, Integer> required = new TreeMap<>();

        Map<String, BigDecimal> regularPricesBySku = new TreeMap<>();

        Map<String, BigDecimal> currentUnitPricesBySku = new TreeMap<>();

        for (FactCart cartItem : cartItems) {

            String skuProductId = cartItem.getProductId();

            if (cartItem.getQty() < 1) {
                throw BusinessRuleException.badRequest(
                        "상품 수량이 올바르지 않습니다: " + skuProductId
                );
            }

            // 재고 처리는 기존 SKU ID 기준 유지
            required.merge(
                    skuProductId,
                    cartItem.getQty(),
                    Integer::sum
            );

            if (currentUnitPricesBySku.containsKey(skuProductId)) {
                continue;
            }

            // SKU ID로 상품 마스터 ID 확인
            DimProductOption option = optionRepository
                    .findBySkuProductId(skuProductId)
                    .orElseThrow(() -> new BusinessRuleException(
                            HttpStatus.CONFLICT,
                            "상품 옵션 정보를 찾을 수 없습니다: " + skuProductId
                    ));

            String masterProductId = option.getMasterProductId();

            // 현재 정상 판매가격 조회
            BigDecimal regularPrice =
                    productMasterPriceService
                            .findCurrentPriceByMasterProductId(
                                    masterProductId
                            )
                            .orElseThrow(() -> new BusinessRuleException(
                                    HttpStatus.CONFLICT,
                                    "현재 정상 판매가격이 없습니다. 상품 가격 이력을 확인해주세요."
                            ));

            // 현재 적용 중인 프로모션 가격 계산
            BigDecimal finalPrice =
                    promotionService.getCurrentSellingPrice(
                            masterProductId,
                            regularPrice
                    );

            regularPricesBySku.put(
                    skuProductId,
                    regularPrice
            );

            currentUnitPricesBySku.put(
                    skuProductId,
                    finalPrice
            );
        }

        return new OrderPricingResult(
                required,
                regularPricesBySku,
                currentUnitPricesBySku
        );
    }
}
