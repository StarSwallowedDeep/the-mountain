package com.themountain.api.service;

import com.themountain.api.dto.order.FactExchangeResponse;
import com.themountain.api.dto.order.FactReturnResponse;
import com.themountain.api.dto.order.OrderItemDto;
import com.themountain.api.dto.order.OrderSummaryResponse;
import com.themountain.api.entity.FactDiscount;
import com.themountain.api.entity.FactSalesOrder;
import com.themountain.api.entity.FactSalesOrderItem;
import com.themountain.api.repository.FactDiscountRepository;
import com.themountain.api.repository.FactExchangeRepository;
import com.themountain.api.repository.FactRefundRepository;
import com.themountain.api.repository.DimProductRepository;
import com.themountain.api.entity.DimProduct;
import com.themountain.api.repository.FactReturnRepository;
import com.themountain.api.repository.FactSalesOrderItemRepository;
import com.themountain.api.service.support.MasterNames;
import com.themountain.api.service.support.ResponseNames;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;
import org.springframework.transaction.annotation.Transactional;

/** 주문 조회 응답의 상세 구성과 할인 내역 매핑을 담당한다. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderSummaryQueryService {
    private final FactSalesOrderItemRepository orderItemRepository;
    private final FactDiscountRepository discountRepository;
    private final FactReturnRepository returnRepository;
    private final FactExchangeRepository exchangeRepository;
    private final FactRefundRepository refundRepository;
    private final DimProductRepository productRepository;
    private final MasterNames masterNames;
    private final ClaimItemSelectionService claimItemSelectionService;

    /** 주문 품목에 상품의 현재 브랜드 이름을 한 번에 묶어 채운다(주문마다 조회하지 않는다). */
    public void fillBrandNames(List<OrderSummaryResponse> summaries) {
        List<OrderItemDto> items = summaries.stream()
                .filter(s -> s.getItems() != null)
                .flatMap(s -> s.getItems().stream())
                .collect(Collectors.toList());
        if (items.isEmpty()) return;
        Map<String, String> brandNames = masterNames.productBrandNames(
                items.stream().map(OrderItemDto::getProductId).collect(Collectors.toSet()));
        items.forEach(i -> i.setBrandName(brandNames.get(i.getProductId())));
    }

    public OrderSummaryResponse buildSummary(FactSalesOrder order, String promotionDiscountType) {

        List<FactSalesOrderItem> orderItems =
                orderItemRepository.findByOrderId(order.getOrderId());

        // 주문 상품 번호 목록
        List<Long> orderItemSeqs = orderItems.stream()
                .map(FactSalesOrderItem::getOrderItemSeq)
                .collect(Collectors.toList());

        // 상품별 프로모션 할인 총액
        Map<Long, BigDecimal> promotionDiscountsByItem = new TreeMap<>();

        if (!orderItemSeqs.isEmpty()) {

            List<FactDiscount> promotionDiscounts =
                    discountRepository.findByOrderItemSeqInAndDiscountType(
                            orderItemSeqs,
                            promotionDiscountType
                    );

            for (FactDiscount discount : promotionDiscounts) {

                if (discount.getOrderItemSeq() == null
                        || discount.getDiscountAmount() == null) {
                    continue;
                }

                promotionDiscountsByItem.merge(
                        discount.getOrderItemSeq(),
                        discount.getDiscountAmount(),
                        BigDecimal::add
                );
            }
        }

        // 품목별 반품 완료 수량
        Map<Long, Long> returnedByItem = new TreeMap<>();
        for (Object[] row : returnRepository.sumFinishedQtyByOrderId(order.getOrderId())) {
            returnedByItem.put(((Number) row[0]).longValue(), ((Number) row[1]).longValue());
        }

        // 품목별 접수 반품·진행 중 교환 수량(신청 가능 수량·리뷰 가능 여부 계산용)
        Map<Long, Long> returnedAllByItem = claimItemSelectionService.returnedQtyBySeq(orderItemSeqs);
        Map<Long, Long> pendingExchangeByItem = claimItemSelectionService.pendingExchangeQtyBySeq(orderItemSeqs);

        // 상품별 주문 당시 가격 정보 구성
        List<OrderItemDto> items = orderItems.stream()
                .map(item -> {

                    BigDecimal unitPrice = item.getUnitPrice() != null
                            ? item.getUnitPrice()
                            : BigDecimal.ZERO;

                    BigDecimal promotionDiscountAmount =
                            promotionDiscountsByItem.getOrDefault(
                                    item.getOrderItemSeq(),
                                    BigDecimal.ZERO
                            );

                    BigDecimal regularUnitPrice = unitPrice;

                    // 정상 단가는 주문 당시 단가에
                    // 프로모션 할인액을 수량으로 나누어 복원한다.
                    if (item.getQty() != null
                            && item.getQty() > 0
                            && promotionDiscountAmount.compareTo(
                                    BigDecimal.ZERO
                            ) > 0) {

                        BigDecimal discountPerUnit =
                                promotionDiscountAmount.divide(
                                        BigDecimal.valueOf(item.getQty()),
                                        2,
                                        RoundingMode.HALF_UP
                                );

                        regularUnitPrice = unitPrice.add(discountPerUnit);
                    }

                    return OrderItemDto.builder()
                            .orderItemSeq(item.getOrderItemSeq())
                            .productId(item.getProductId())
                            .productName(item.getProductName())
                            .color(item.getColor())
                            .size(item.getSize())
                            .qty(item.getQty())
                            .regularUnitPrice(regularUnitPrice)
                            .unitPrice(unitPrice)
                            .promotionDiscountAmount(
                                    promotionDiscountAmount
                            )
                            .amount(item.getAmount())
                            .claimableQty(claimItemSelectionService.claimableQty(item,
                                    returnedAllByItem.getOrDefault(item.getOrderItemSeq(), 0L),
                                    pendingExchangeByItem.getOrDefault(item.getOrderItemSeq(), 0L)))
                            .returnedQty(returnedByItem.getOrDefault(item.getOrderItemSeq(), 0L).intValue())
                            .reviewable(isReviewable(item,
                                    returnedAllByItem.getOrDefault(item.getOrderItemSeq(), 0L),
                                    pendingExchangeByItem.getOrDefault(item.getOrderItemSeq(), 0L)))
                            .build();
                })
                .collect(Collectors.toList());

        BigDecimal refunded = refundRepository.sumCompletedAmountByOrderId(order.getOrderId());
        BigDecimal netAmount = order.getNetAmount() != null ? order.getNetAmount() : BigDecimal.ZERO;
        BigDecimal finalAmount = netAmount.subtract(refunded).max(BigDecimal.ZERO);

        List<FactExchangeResponse> exchanges = orderItemSeqs.isEmpty() ? List.of()
                : ResponseNames.fillList(exchangeRepository.findByOrderItemSeqIn(orderItemSeqs).stream()
                        .map(FactExchangeResponse::from).collect(Collectors.toList()));
        fillNewOptions(exchanges);

        return OrderSummaryResponse.builder()
                .orderId(order.getOrderId())
                .orderDate(order.getOrderDate())
                .status(order.getStatus())
                .totalAmount(order.getTotalAmount())
                .shippingFee(order.getShippingFee())
                .couponAmount(order.getCouponAmount())
                .pointAmount(order.getPointAmount())
                .netAmount(order.getNetAmount())
                .refundedAmount(refunded)
                .finalAmount(finalAmount)
                .shippingName(order.getShippingName())
                .shippingPhone(order.getShippingPhone())
                .shippingAddress(order.getShippingAddress())
                .paymentMethod(order.getPaymentMethod())
                .items(items)
                .returns(orderItemSeqs.isEmpty() ? List.of()
                        : ResponseNames.fillList(returnRepository.findByOrderItemSeqIn(orderItemSeqs).stream()
                                .map(FactReturnResponse::from).collect(Collectors.toList())))
                .exchanges(exchanges)
                .build();
    }

    private boolean isReviewable(FactSalesOrderItem item, long returned, long pendingExchange) {
        return item.getQty() != null && item.getQty() > returned && pendingExchange == 0;
    }

    private void fillNewOptions(List<FactExchangeResponse> exchanges) {
        Set<String> ids = exchanges.stream().map(FactExchangeResponse::getNewProductId)
                .filter(id -> id != null && !id.isBlank()).collect(Collectors.toSet());
        if (ids.isEmpty()) return;
        Map<String, DimProduct> byId = productRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(DimProduct::getProductId, p -> p));
        for (FactExchangeResponse e : exchanges) {
            DimProduct p = byId.get(e.getNewProductId());
            if (p != null) {
                e.setNewColor(p.getColor());
                e.setNewSize(p.getSize());
            }
        }
    }
}
