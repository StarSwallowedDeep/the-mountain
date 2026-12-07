package com.themountain.api.dto.promotion;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 프로모션 대상 상품 조회 응답 DTO.
 *
 * 가격은 상품 마스터의 정상 가격 이력과
 * 프로모션 설정을 기준으로 계산한다.
 *
 * 행사 가격은 DB에 저장된 고정 가격 또는
 * 할인율을 적용해 계산한 가격이다.
 */
@Data
public class DimPromotionProductResponse {

    /** 프로모션 상품 연결 ID */
    private Long promotionProductId;

    /** 프로모션 ID */
    private Long promotionId;

    /** 상품 마스터 ID */
    private String masterProductId;

    /** 상품명 */
    private String productName;

    /** 스타일 코드 */
    private String styleCode;

    /** 상품 대표 이미지 */
    private String imageUrl;

    /** 정상 판매 가격 */
    private BigDecimal regularPrice;

    /** 실제 적용되는 행사 판매 가격 */
    private BigDecimal salePrice;

    /** 자동 계산된 할인율 (%) */
    private BigDecimal discountRate;

    /** 행사 가격 계산 방식: FIXED_PRICE 또는 PERCENTAGE */
    private String promotionType;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
