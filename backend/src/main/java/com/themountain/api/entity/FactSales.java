package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 도메인: F. 채널 / 판매 / 정산
 * 원본 테이블: fact_sales
 */
@Data
@Entity
@Table(name = "fact_sales", indexes = {
        @Index(name = "idx_fact_sales_source_item", columnList = "source_order_item_seq"),
        @Index(name = "idx_fact_sales_source_return", columnList = "source_return_id")
})
public class FactSales {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_item_id")
    private Long orderItemId;
    @Column(name = "product_id", nullable = false)
    private String productId;
    @Column(name = "channel_id", nullable = false)
    private String channelId;
    @Column(name = "store_id")
    private Long storeId;
    @Column(name = "customer_id")
    private String customerId;
    @Column(name = "sale_date", nullable = false)
    private LocalDate saleDate;
    @Column(name = "qty", nullable = false)
    private Integer qty;
    @Column(name = "sales_amount", nullable = false)
    private BigDecimal salesAmount;  // 프로모션 적용 후·쿠폰/포인트 차감 전 금액
    @Column(name = "discount_amount", nullable = false)
    private BigDecimal discountAmount = BigDecimal.ZERO;  // 프로모션 할인액(서버 계산)
    @Column(name = "coupon_amount", nullable = false)
    private BigDecimal couponAmount = BigDecimal.ZERO;  // 쿠폰 할인액(포인트 제외, 매장 판매는 0)
    @Column(name = "cost_amount", nullable = false)
    private BigDecimal costAmount;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    // 자동 경로(배송 완료·교환)의 중복 방지 키라 수동 등록 요청에서는 받지 않는다. 오프라인 판매 입력은 NULL
    @Column(name = "source_order_item_seq")
    private Long sourceOrderItemSeq;  // 이 매출의 원천이 된 온라인 주문 항목(N영역). 오프라인 현장결제는 NULL
    // 반품 환불 시 만든 매출 차감 행(수량·금액·원가가 음수)의 중복 방지 키. 일반 판매 행은 NULL
    @Column(name = "source_return_id")
    private Long sourceReturnId;
}
