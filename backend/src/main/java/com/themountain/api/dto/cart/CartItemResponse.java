package com.themountain.api.dto.cart;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 장바구니 응답 DTO.
 *
 * 모든 가격은 조회 시점에 백엔드에서 계산한다.
 * 가격은 fact_cart에 저장하지 않는다.
 */
@Data
public class CartItemResponse {

    private Long cartId;
    private String productId;
    private String productName;
    private String brandName;
    private String productImage;

    // 실제 적용되는 최종 판매가격
    private Integer price;

    // 프로모션 적용 전 정상 판매가격
    private Integer regularPrice;

    // 프로모션 할인율
    private Integer discountRate;

    // 적용 중인 프로모션명
    private String promotionName;

    private String color;
    private String size;
    private Integer qty;
    private String status;

    // SKU 판매 상태(판매중/품절/단종/입고예정). 목록 조회에서만 채운다.
    private String statusCode;
    private LocalDateTime addedAt;
}
