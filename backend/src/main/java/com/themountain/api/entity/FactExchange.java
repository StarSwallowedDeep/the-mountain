package com.themountain.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 주문 상품별 교환 신청 및 회수·검수·재출고 진행 정보. */
@Data
@Entity
@Table(name = "fact_exchange")
public class FactExchange {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "exchange_id")
    private Long exchangeId;

    @Column(name = "order_item_seq", nullable = false)
    private Long orderItemSeq;

    /** 교환 신청 당시 회수 대상 SKU. 교환 완료 후 주문 품목 SKU가 바뀌어도 이력 보존. */
    @Column(name = "source_product_id")
    private String sourceProductId;

    /** 교환받을 SKU(product_id). */
    @Column(name = "new_product_id", nullable = false)
    private String newProductId;

    @Column(name = "qty")
    private Integer qty;

    @Column(name = "reason")
    private String reason;

    @Column(name = "exchange_date", nullable = false)
    private LocalDate exchangeDate;

    @Column(name = "claim_reason_cd")
    private String claimReasonCd;

    /** 접수/수거중/검수대기/교환상품준비중/교환상품배송중/교환완료/거절 */
    @Column(name = "status")
    private String status;

    /** 정상 또는 불량. 회수된 기존 상품의 검수 결과. */
    @Column(name = "inspection_condition")
    private String inspectionCondition;

    /** 교환 상품 배송(fact_delivery, EXCHANGE). 교환 상품 출고 시 채워진다. */
    @Column(name = "delivery_id")
    private String deliveryId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
