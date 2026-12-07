package com.themountain.api.service.support;

/** 주문·클레임 상태 문자열(DB에 저장되는 값) 모음. */
public final class OrderStatus {

    public static final String PAID = "결제완료";
    public static final String SHIPPING = "배송중";
    public static final String DELIVERED = "배송완료";
    public static final String CONFIRMED = "구매확정";
    public static final String CANCELED = "취소";
    public static final String RETURN_REQUESTED = "반품접수";
    public static final String RETURN_COMPLETED = "반품완료";
    public static final String EXCHANGE_REQUESTED = "교환접수";
    public static final String PICKING_UP = "수거중";
    public static final String INSPECTION_PENDING = "검수대기";
    public static final String EXCHANGE_PREPARING = "교환상품준비중";
    public static final String EXCHANGE_SHIPPING = "교환상품배송중";
    public static final String EXCHANGE_COMPLETED = "교환완료";

    // 매출 집계에서 빼는 상태(JPQL의 NOT IN 목록). @Query에서 쓰도록 컴파일 타임 상수로 둔다.
    public static final String EXCLUDED_FROM_SALES_IN = "('" + CANCELED + "', '" + RETURN_REQUESTED + "', '"
            + RETURN_COMPLETED + "', '" + EXCHANGE_REQUESTED + "', '" + PICKING_UP + "', '" + INSPECTION_PENDING
            + "', '" + EXCHANGE_PREPARING + "', '" + EXCHANGE_SHIPPING + "')";

    private OrderStatus() {
    }
}