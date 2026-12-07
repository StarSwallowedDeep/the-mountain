package com.themountain.api.service;

import com.themountain.api.exception.BusinessRuleException;

import com.themountain.api.dto.claim.ClaimRequest;
import com.themountain.api.dto.claim.ClaimResponse;
import com.themountain.api.entity.DimProduct;
import com.themountain.api.entity.FactExchange;
import com.themountain.api.entity.FactSalesOrder;
import com.themountain.api.entity.FactSalesOrderItem;
import com.themountain.api.repository.DimProductRepository;
import com.themountain.api.repository.FactExchangeRepository;
import com.themountain.api.repository.FactSalesOrderItemRepository;
import com.themountain.api.repository.FactSalesOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.Objects;
import com.themountain.api.service.support.OrderStatus;

/**
 * 주문 교환 접수 흐름을 담당한다.
 * ClaimService.processClaim()에서 시작된 기존 트랜잭션에 필수 참여한다.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExchangeClaimService {

    private final FactSalesOrderItemRepository orderItemRepository;
    private final DimProductRepository productRepository;
    private final FactExchangeRepository exchangeRepository;
    private final FactSalesOrderRepository orderRepository;
    private final OrderStatusHistoryService orderStatusHistoryService;
    private final ClaimItemSelectionService claimItemSelectionService;
    private final InventoryService inventoryService;

    @Transactional(propagation = Propagation.MANDATORY)
    public ClaimResponse processExchange(FactSalesOrder order, ClaimRequest req) {
        List<ClaimItemSelectionService.ClaimLine> lines = claimItemSelectionService.getClaimLines(
                order.getOrderId(), req.getOrderItemSeqs(), req.getQuantities());

        List<FactSalesOrderItem> orderItems = orderItemRepository.findByOrderId(order.getOrderId());
        Map<Long, FactSalesOrderItem> itemBySeq = orderItems.stream()
                .collect(Collectors.toMap(FactSalesOrderItem::getOrderItemSeq, item -> item));
        LocalDateTime now = LocalDateTime.now();
        long lastExchangeId = 0L;

        for (ClaimItemSelectionService.ClaimLine line : lines) {
            Long seq = line.orderItemSeq();
            int qty = line.qty();
            FactSalesOrderItem item = itemBySeq.get(seq);
            if (item == null) {
                throw BusinessRuleException.badRequest("현재 주문에 포함되지 않은 상품이 선택되었습니다.");
            }

            String targetProductId = req.getExchangeProductIds() == null
                    ? null : req.getExchangeProductIds().get(seq);
            if (targetProductId == null || targetProductId.isBlank()) {
                throw BusinessRuleException.badRequest("각 교환 상품의 변경할 사이즈/색상을 선택해주세요.");
            }

            DimProduct sourceProduct = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> BusinessRuleException.notFound("기존 주문 상품 정보를 찾을 수 없습니다."));
            DimProduct targetProduct = productRepository.findById(targetProductId)
                    .orElseThrow(() -> BusinessRuleException.notFound("선택한 교환 상품을 찾을 수 없습니다."));

            if (!Objects.equals(sourceProduct.getStyleCode(), targetProduct.getStyleCode())) {
                throw BusinessRuleException.badRequest("교환은 동일 스타일의 색상 또는 사이즈 변경만 가능합니다.");
            }
            if ("사이즈 교환".equals(req.getReason())
                    && Objects.equals(sourceProduct.getSize(), targetProduct.getSize())) {
                throw BusinessRuleException.badRequest("사이즈 교환은 다른 사이즈를 선택해주세요.");
            }
            if ("색상 교환".equals(req.getReason())
                    && Objects.equals(sourceProduct.getColor(), targetProduct.getColor())) {
                throw BusinessRuleException.badRequest("색상 교환은 다른 색상을 선택해주세요.");
            }
            if (InventoryService.PRODUCT_DISCONTINUED.equals(targetProduct.getStatusCode())
                    || InventoryService.PRODUCT_COMING.equals(targetProduct.getStatusCode())) {
                throw BusinessRuleException.badRequest("단종 또는 입고예정 상품은 교환 상품으로 선택할 수 없습니다.");
            }
            long availableQty = inventoryService.getAvailableQty(targetProductId);
            if (availableQty < qty) {
                throw BusinessRuleException.badRequest("선택한 교환 상품의 재고가 부족해 교환을 신청할 수 없습니다. (재고 " + Math.max(availableQty, 0L) + "개)");
            }

            FactExchange exchange = new FactExchange();
            exchange.setOrderItemSeq(seq);
            exchange.setSourceProductId(item.getProductId());
            exchange.setNewProductId(targetProductId);
            exchange.setQty(qty);
            exchange.setReason(req.getReason());
            exchange.setClaimReasonCd(req.getClaimReasonCd() != null ? req.getClaimReasonCd() : "CHANGE_MIND");
            exchange.setExchangeDate(LocalDate.now());
            exchange.setStatus(OrderStatus.PICKING_UP);
            exchange.setCreatedAt(now);
            exchange.setUpdatedAt(now);
            lastExchangeId = exchangeRepository.save(exchange).getExchangeId();
        }

        String previousStatus = order.getStatus();
        order.setStatus(OrderStatus.PICKING_UP);
        order.setUpdatedAt(now);
        orderRepository.save(order);

        // 주문 상태 이력은 OrderStatusHistoryService 로만 남긴다(가이드 2-2)
        orderStatusHistoryService.recordOrderStatusHist(order.getOrderId(), previousStatus, OrderStatus.PICKING_UP,
                "CUSTOMER", order.getCustomerId(), "교환 신청 접수 및 자동 수거 진행", now);

        return ClaimResponse.builder()
                .claimId(lastExchangeId)
                .claimType("교환")
                .status(OrderStatus.PICKING_UP)
                .message("교환 신청이 접수되어 수거 단계로 자동 진행됩니다. 회수 및 검수 후 교환 상품을 발송합니다.")
                .build();
    }
}
