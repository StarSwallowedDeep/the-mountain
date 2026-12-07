package com.themountain.api.service;

import com.themountain.api.entity.FactDiscount;
import com.themountain.api.entity.FactSalesOrderItem;
import com.themountain.api.repository.FactDiscountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** 주문 항목별 프로모션·쿠폰·포인트 할인 내역을 기록한다. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderDiscountService {
    public static final String PROMOTION_TYPE = "프로모션";
    public static final String COUPON_TYPE = "쿠폰";

    private final FactDiscountRepository discountRepository;

    @Transactional
    public void recordDiscounts(
            List<FactSalesOrderItem> items,
            Map<String, BigDecimal> regularPricesBySku,
            BigDecimal couponAmount,
            BigDecimal pointAmount,
            BigDecimal totalAmount,
            LocalDateTime now,
            String promotionDiscountType
    ) {

        if (items.isEmpty()) {
            return;
        }

        // 품목별 반올림으로 합계가 어긋나지 않도록 마지막 품목에 남은 금액을 모아 배분한다.
        BigDecimal couponAllocated = BigDecimal.ZERO;
        BigDecimal pointAllocated = BigDecimal.ZERO;
        int index = 0;

        for (FactSalesOrderItem item : items) {

            boolean last = index++ == items.size() - 1;

            BigDecimal regularPrice =
                    regularPricesBySku.get(item.getProductId());

            BigDecimal salePrice = item.getUnitPrice();

            // 프로모션 할인 내역
            if (regularPrice != null
                    && salePrice != null
                    && regularPrice.compareTo(salePrice) > 0) {

                BigDecimal promotionDiscount =
                        regularPrice.subtract(salePrice)
                                .multiply(
                                        BigDecimal.valueOf(item.getQty())
                                )
                                .setScale(0, RoundingMode.HALF_UP);

                if (promotionDiscount.compareTo(BigDecimal.ZERO) > 0) {

                    FactDiscount discount = new FactDiscount();

                    discount.setOrderItemSeq(item.getOrderItemSeq());
                    discount.setDiscountType(promotionDiscountType);
                    discount.setDiscountAmount(promotionDiscount);
                    discount.setCreatedAt(now);
                    discount.setUpdatedAt(now);

                    discountRepository.save(discount);
                }
            }

            if (totalAmount.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            BigDecimal ratio = item.getAmount()
                    .divide(
                            totalAmount,
                            10,
                            RoundingMode.HALF_UP
                    );

            // 쿠폰 할인 배분
            if (couponAmount.compareTo(BigDecimal.ZERO) > 0) {

                BigDecimal couponShare = last
                        ? couponAmount.subtract(couponAllocated).max(BigDecimal.ZERO)
                        : couponAmount.multiply(ratio).setScale(0, RoundingMode.HALF_UP)
                                .min(couponAmount.subtract(couponAllocated));
                couponAllocated = couponAllocated.add(couponShare);

                FactDiscount discount = new FactDiscount();

                discount.setOrderItemSeq(item.getOrderItemSeq());
                discount.setDiscountType(COUPON_TYPE);
                discount.setDiscountAmount(couponShare);
                discount.setCreatedAt(now);
                discount.setUpdatedAt(now);

                discountRepository.save(discount);
            }

            // 포인트 할인 배분
            if (pointAmount.compareTo(BigDecimal.ZERO) > 0) {

                BigDecimal pointShare = last
                        ? pointAmount.subtract(pointAllocated).max(BigDecimal.ZERO)
                        : pointAmount.multiply(ratio).setScale(0, RoundingMode.HALF_UP)
                                .min(pointAmount.subtract(pointAllocated));
                pointAllocated = pointAllocated.add(pointShare);

                FactDiscount discount = new FactDiscount();

                discount.setOrderItemSeq(item.getOrderItemSeq());
                discount.setDiscountType("포인트할인");
                discount.setDiscountAmount(pointShare);
                discount.setCreatedAt(now);
                discount.setUpdatedAt(now);

                discountRepository.save(discount);
            }
        }
    }
}
