package com.themountain.api.service;

import java.math.BigDecimal;

/** 장바구니 응답 생성에 사용하는 비영속 가격 정보. */
final class CartPriceInfo {
    BigDecimal regularPrice;
    BigDecimal finalPrice;
    Integer discountRate;
    String promotionName;
}
