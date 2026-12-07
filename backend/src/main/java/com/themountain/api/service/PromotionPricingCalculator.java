package com.themountain.api.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import com.themountain.api.exception.BusinessRuleException;

/**
 * 프로모션 가격 계산 및 원 단위 정규화.
 * 계산식과 예외 조건은 기존 PromotionService 구현을 그대로 유지한다.
 */
@Component
public class PromotionPricingCalculator {

    public BigDecimal normalizeWon(BigDecimal price) {
        try {
            return price.setScale(0, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException ex) {
            throw new BusinessRuleException(
                    HttpStatus.BAD_REQUEST,
                    "가격은 원 단위 정수로 입력해주세요."
            );
        }
    }

    public BigDecimal calculatePercentageSalePrice(
            BigDecimal regularPrice,
            BigDecimal discountRate
    ) {
        if (discountRate == null
                || discountRate.compareTo(BigDecimal.ZERO) <= 0
                || discountRate.compareTo(new BigDecimal("99.99")) > 0) {
            throw new BusinessRuleException(
                    HttpStatus.BAD_REQUEST,
                    "프로모션 할인율이 올바르지 않습니다."
            );
        }

        BigDecimal salePrice = regularPrice
                .multiply(BigDecimal.ONE.subtract(
                        discountRate.divide(
                                new BigDecimal("100"),
                                6,
                                RoundingMode.HALF_UP
                        )
                ))
                .setScale(0, RoundingMode.HALF_UP);

        if (salePrice.compareTo(BigDecimal.ZERO) <= 0
                || salePrice.compareTo(regularPrice) >= 0) {

            throw new BusinessRuleException(
                    HttpStatus.BAD_REQUEST,
                    "할인율을 적용한 행사 가격이 올바르지 않습니다."
            );
        }

        return salePrice;
    }

    public BigDecimal calculateDiscountRate(
            BigDecimal regularPrice,
            BigDecimal salePrice
    ) {
        if (regularPrice == null
                || regularPrice.signum() <= 0
                || salePrice == null
                || salePrice.compareTo(regularPrice) >= 0) {

            return BigDecimal.ZERO.setScale(2);
        }

        return regularPrice.subtract(salePrice)
                .multiply(new BigDecimal("100"))
                .divide(
                        regularPrice,
                        2,
                        RoundingMode.HALF_UP
                );
    }
}
