package com.themountain.api.dto.order;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class OrderItemDto {

    private Long orderItemSeq;
    private String productId;
    private String productName;
    private String brandName;
    private String color;
    private String size;
    private Integer qty;

    // 프로모션 적용 전 단가
    private BigDecimal regularUnitPrice;

    // 프로모션 적용 후 주문 당시 단가
    private BigDecimal unitPrice;

    // 해당 상품에 적용된 프로모션 할인 총액
    private BigDecimal promotionDiscountAmount;

    // 주문 당시 상품 합계 금액
    private BigDecimal amount;

    // 아직 반품·교환을 신청할 수 있는 남은 수량
    private Integer claimableQty;

    // 반품이 끝난(완료·불량) 수량
    private Integer returnedQty;

    // 이 품목으로 리뷰를 쓸 수 있는지(반품하고 남은 수량이 있고 진행 중인 교환이 없을 때)
    private Boolean reviewable;
}
