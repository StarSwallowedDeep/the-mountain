package com.themountain.api.service;

import com.themountain.api.dto.claim.AdminExchangeResponse;
import com.themountain.api.entity.DimProduct;
import com.themountain.api.entity.FactDiscount;
import com.themountain.api.entity.FactExchange;
import com.themountain.api.entity.FactSalesOrder;
import com.themountain.api.entity.FactSalesOrderItem;
import com.themountain.api.entity.FactStockIn;
import com.themountain.api.entity.FactStockOut;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.DimProductRepository;
import com.themountain.api.repository.FactDeliveryRepository;
import com.themountain.api.repository.FactDiscountRepository;
import com.themountain.api.repository.FactExchangeRepository;
import com.themountain.api.repository.FactSalesOrderItemRepository;
import com.themountain.api.repository.FactSalesOrderRepository;
import com.themountain.api.repository.FactStockInRepository;
import com.themountain.api.repository.FactStockOutRepository;
import com.themountain.api.service.support.ResponseNames;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import com.themountain.api.service.support.OrderStatus;
import com.themountain.api.service.support.ChannelDefaults;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExchangeService {
    private final FactExchangeRepository exchangeRepository;
    private final FactSalesOrderItemRepository orderItemRepository;
    private final FactSalesOrderRepository orderRepository;
    private final DimProductRepository productRepository;
    private final FactStockInRepository stockInRepository;
    private final FactStockOutRepository stockOutRepository;
    private final InventoryService inventoryService;
    private final OrderStatusHistoryService orderStatusHistoryService;
    private final SalesRecordingService salesRecordingService;
    private final DeliveryAutomationService deliveryAutomationService;
    private final FactDeliveryRepository deliveryRepository;
    private final FactDiscountRepository discountRepository;

    public Page<AdminExchangeResponse> listExchanges(Pageable pageable) {
        Page<FactExchange> page = exchangeRepository.findAll(pageable);
        List<FactExchange> exchanges = page.getContent();

        // 목록 행마다 주문상품·주문·상품을 따로 조회하지 않도록 한 번에 읽어 둔다.
        Map<Long, FactSalesOrderItem> itemsBySeq = orderItemRepository.findAllById(
                        exchanges.stream().map(FactExchange::getOrderItemSeq).filter(Objects::nonNull).distinct().toList())
                .stream().collect(Collectors.toMap(FactSalesOrderItem::getOrderItemSeq, Function.identity()));
        Map<String, FactSalesOrder> ordersById = orderRepository.findAllById(
                        itemsBySeq.values().stream().map(FactSalesOrderItem::getOrderId).distinct().toList())
                .stream().collect(Collectors.toMap(FactSalesOrder::getOrderId, Function.identity()));
        List<String> productIds = Stream.concat(
                        exchanges.stream().map(e -> sourceProductId(e, itemsBySeq.get(e.getOrderItemSeq()))),
                        exchanges.stream().map(FactExchange::getNewProductId))
                .filter(Objects::nonNull).distinct().toList();
        Map<String, DimProduct> productsById = productRepository.findAllById(productIds)
                .stream().collect(Collectors.toMap(DimProduct::getProductId, Function.identity()));

        return ResponseNames.fillPage(page.map(e -> {
            FactSalesOrderItem item = itemsBySeq.get(e.getOrderItemSeq());
            FactSalesOrder order = item == null ? null : ordersById.get(item.getOrderId());
            String sourceProductId = sourceProductId(e, item);
            return toResponse(e, item, order,
                    sourceProductId == null ? null : productsById.get(sourceProductId),
                    productsById.get(e.getNewProductId()));
        }));
    }

    /** 관리자가 회수된 기존 상품을 검수하고 교환 상품 출고 준비 단계로 넘긴다. */
    @Transactional
    public AdminExchangeResponse completeInspection(Long exchangeId, String condition) {
        if (!"NORMAL".equals(condition) && !"DEFECT".equals(condition)) {
            throw BusinessRuleException.badRequest("검수 결과는 정상 또는 불량 중 하나를 선택해 주세요.");
        }
        // 교환 행을 먼저 잠가 같은 교환이 동시에 두 번 검수(회수 재고 이중 입고)되지 않게 한다.
        FactExchange exchange = exchangeRepository.findByIdForUpdate(exchangeId)
                .orElseThrow(() -> BusinessRuleException.notFound("교환 건을 찾을 수 없습니다."));
        if (!OrderStatus.INSPECTION_PENDING.equals(exchange.getStatus())) {
            throw BusinessRuleException.badRequest("검수대기 상태의 교환만 검수할 수 있습니다.");
        }
        FactSalesOrderItem item = orderItemRepository.findById(exchange.getOrderItemSeq())
                .orElseThrow(() -> BusinessRuleException.notFound("기존 주문 상품을 찾을 수 없습니다."));
        FactSalesOrder order = orderRepository.findByOrderIdForUpdate(item.getOrderId())
                .orElseThrow(() -> BusinessRuleException.notFound("주문을 찾을 수 없습니다."));
        LocalDateTime now = LocalDateTime.now();

        String sourceProductId = sourceProductId(exchange, item);
        if ("NORMAL".equals(condition)) {
            // 회수한 상품은 원 출고 창고로 되돌린다.
            String warehouseId = inventoryService.returnWarehouseId(order.getOrderId(), sourceProductId);
            FactStockIn stockIn = new FactStockIn();
            stockIn.setProductId(sourceProductId);
            stockIn.setWarehouseId(warehouseId);
            stockIn.setQty(exchange.getQty() == null ? item.getQty() : exchange.getQty());
            stockIn.setSourceType("교환회수입고");
            stockIn.setStockInDate(LocalDate.now());
            stockInRepository.save(stockIn);
            inventoryService.recordTxn(sourceProductId, warehouseId, "입고",
                    stockIn.getQty(), InventoryService.INV_NORMAL, "교환회수", String.valueOf(exchangeId), now);
            inventoryService.syncStatus(sourceProductId);
            log.info("[Exchange] 회수 입고 exchangeId={} productId={} qty={}", exchangeId, sourceProductId, stockIn.getQty());
        }

        exchange.setInspectionCondition(condition);
        exchange.setStatus(OrderStatus.EXCHANGE_PREPARING);
        exchangeRepository.save(exchange);
        String previousOrderStatus = order.getStatus();
        syncOrderStatusFromExchanges(order.getOrderId(), OrderStatus.EXCHANGE_PREPARING);
        orderStatusHistoryService.recordOrderStatusHist(order.getOrderId(), previousOrderStatus, order.getStatus(),
                "ADMIN", null, "교환 상품 출고 준비 시작", now);
        log.info("[Exchange] 검수 완료 exchangeId={} condition={} orderId={}", exchangeId, condition, order.getOrderId());
        return ResponseNames.fillOne(toResponse(exchange));
    }

    /**
     * 스케줄러가 교환 1건을 다음 단계로 넘긴다. 건별로 트랜잭션을 분리해 한 건의 실패가
     * 다른 건의 처리 결과를 롤백시키지 않게 하고, 잠금 후 상태를 다시 확인해 중복 진행을 막는다.
     *
     * @return 상태를 실제로 변경했으면 true
     */
    @Transactional
    public boolean progressScheduledExchange(Long exchangeId, String expectedStatus, String nextStatus, LocalDateTime now) {
        FactExchange exchange = exchangeRepository.findByIdForUpdate(exchangeId).orElse(null);
        if (exchange == null || !Objects.equals(expectedStatus, exchange.getStatus())) return false;
        return progress(exchange, nextStatus, now);
    }

    /**
     * 교환 상품을 출고한다. 재고가 부족하거나 판매 불가 상품이면 false를 돌려 다음 실행까지 대기한다.
     */
    @Transactional
    public boolean shipExchangeProduct(Long exchangeId, LocalDateTime now) {
        FactExchange exchange = exchangeRepository.findByIdForUpdate(exchangeId).orElse(null);
        if (exchange == null || !OrderStatus.EXCHANGE_PREPARING.equals(exchange.getStatus())) return false;
        FactSalesOrderItem sourceItem = orderItemRepository.findById(exchange.getOrderItemSeq())
                .orElseThrow(() -> BusinessRuleException.notFound("기존 주문 상품을 찾을 수 없습니다."));
        FactSalesOrder order = orderRepository.findByOrderIdForUpdate(sourceItem.getOrderId())
                .orElseThrow(() -> BusinessRuleException.notFound("주문을 찾을 수 없습니다."));
        DimProduct target = productRepository.findByIdForUpdate(exchange.getNewProductId())
                .orElseThrow(() -> BusinessRuleException.notFound("교환 상품을 찾을 수 없습니다."));
        int qty = exchange.getQty() == null ? sourceItem.getQty() : exchange.getQty();
        // 정상 주문의 예약 재고를 침범하지 않는다. 출고 우선순위 순으로 수량 전부를 내줄 수 있는 판매용 창고를 고른다.
        // 재고가 부족하면 다음 스케줄 실행까지 대기한다.
        String warehouseId = inventoryService.allocateWarehouse(target.getProductId(), qty);
        if (warehouseId == null || InventoryService.PRODUCT_DISCONTINUED.equals(target.getStatusCode())
                || InventoryService.PRODUCT_COMING.equals(target.getStatusCode())) {
            return false;
        }

        FactStockOut stockOut = new FactStockOut();
        stockOut.setProductId(target.getProductId());
        stockOut.setWarehouseId(warehouseId);
        stockOut.setQty(qty);
        stockOut.setDestType("교환출고");
        stockOut.setStockOutDate(LocalDate.now());
        stockOut.setOrderId(order.getOrderId());
        stockOut.setChannelId(ChannelDefaults.ONLINE);
        stockOut.setReason("교환상품 출고 #" + exchange.getExchangeId());
        // refId에 exchangeId를 사용해 일반 주문 출고 원장과 구분한다.
        inventoryService.recordTxn(target.getProductId(), warehouseId, "출고", -qty,
                InventoryService.INV_NORMAL, "교환", String.valueOf(exchange.getExchangeId()), now);
        stockOutRepository.save(stockOut);
        inventoryService.syncStatus(target.getProductId());
        log.info("[Exchange] 교환 상품 출고 exchangeId={} productId={} qty={}", exchangeId, target.getProductId(), qty);
        // 교환 상품 배송 행(택배사·운송장·출고일·추적)을 일반 배송과 같은 공용 서비스로 만든다. 이미 있으면 다시 만들지 않는다.
        if (exchange.getDeliveryId() == null) {
            exchange.setDeliveryId(deliveryAutomationService.startExchangeDelivery(order.getOrderId(), now).getDeliveryId());
        }
        progress(exchange, OrderStatus.EXCHANGE_SHIPPING, now);
        return true;
    }

    private boolean progress(FactExchange exchange, String nextStatus, LocalDateTime now) {
        FactSalesOrderItem item = orderItemRepository.findById(exchange.getOrderItemSeq()).orElse(null);
        if (item == null) return false;
        String previousOrderStatus = orderRepository.findById(item.getOrderId())
                .map(FactSalesOrder::getStatus).orElse(null);
        if (OrderStatus.EXCHANGE_COMPLETED.equals(nextStatus)) {
            productRepository.findById(exchange.getNewProductId()).ifPresent(target -> {
                int exchangedQty = exchange.getQty() == null ? item.getQty() : exchange.getQty();
                if (exchangedQty >= item.getQty()) {
                    // 품목 전량 교환: 품목의 상품만 새 상품으로 바꾼다.
                    item.setProductId(target.getProductId());
                    item.setProductName(target.getProductName());
                    item.setColor(target.getColor());
                    item.setSize(target.getSize());
                    orderItemRepository.save(item);
                } else {
                    splitItemForExchange(item, exchangedQty, target, now);
                }
            });
        }
        exchange.setStatus(nextStatus);
        exchangeRepository.save(exchange);
        if (OrderStatus.EXCHANGE_COMPLETED.equals(nextStatus) && exchange.getDeliveryId() != null) {
            // 교환 배송 완료: 완료일·'배송완료' 추적 행을 채운다(이미 채워진 값은 유지).
            deliveryRepository.findById(exchange.getDeliveryId())
                    .ifPresent(delivery -> deliveryAutomationService.completeDelivery(delivery, now));
        }
        syncOrderStatusFromExchanges(item.getOrderId(), nextStatus);
        String currentOrderStatus = orderRepository.findById(item.getOrderId())
                .map(FactSalesOrder::getStatus).orElse(nextStatus);
        if (!Objects.equals(previousOrderStatus, currentOrderStatus)) {
            orderStatusHistoryService.recordOrderStatusHist(item.getOrderId(), previousOrderStatus, currentOrderStatus,
                    "SYSTEM", null, "교환 자동 진행", now);
        }
        return true;
    }

    /**
     * 일부 수량만 교환하면 주문 품목을 둘로 나눈다: 기존 품목은 남은 수량(옛 상품), 새 품목은 교환된 수량(새 상품).
     * 금액·할인은 수량 비율로 나누고, 이미 기록된 판매 실적은 교환된 몫만큼 덜어 낸다.
     */
    private void splitItemForExchange(FactSalesOrderItem item, int exchangedQty, DimProduct target, LocalDateTime now) {
        int originalQty = item.getQty();
        BigDecimal movedAmount = share(item.getAmount(), exchangedQty, originalQty);

        FactSalesOrderItem moved = new FactSalesOrderItem();
        moved.setOrderId(item.getOrderId());
        moved.setProductId(target.getProductId());
        moved.setProductName(target.getProductName());
        moved.setColor(target.getColor());
        moved.setSize(target.getSize());
        moved.setQty(exchangedQty);
        moved.setUnitPrice(item.getUnitPrice());
        moved.setAmount(movedAmount);
        FactSalesOrderItem savedMoved = orderItemRepository.save(moved);

        for (FactDiscount discount : discountRepository.findByOrderItemSeq(item.getOrderItemSeq())) {
            BigDecimal movedDiscount = share(discount.getDiscountAmount(), exchangedQty, originalQty);
            FactDiscount copy = new FactDiscount();
            copy.setOrderItemSeq(savedMoved.getOrderItemSeq());
            copy.setDiscountType(discount.getDiscountType());
            copy.setDiscountAmount(movedDiscount);
            discountRepository.save(copy);
            discount.setDiscountAmount(discount.getDiscountAmount().subtract(movedDiscount));
            discountRepository.save(discount);
        }

        salesRecordingService.releaseSplitQty(item.getOrderItemSeq(), exchangedQty);

        item.setQty(originalQty - exchangedQty);
        item.setAmount((item.getAmount() == null ? BigDecimal.ZERO : item.getAmount()).subtract(movedAmount));
        orderItemRepository.save(item);
        log.info("[Exchange] 품목 분할 orderItemSeq={} -> 새 품목 {} (교환 {}개)", item.getOrderItemSeq(), savedMoved.getOrderItemSeq(), exchangedQty);
    }

    private static BigDecimal share(BigDecimal amount, int part, int whole) {
        if (amount == null || whole <= 0) return BigDecimal.ZERO;
        return amount.multiply(BigDecimal.valueOf(part)).divide(BigDecimal.valueOf(whole), 0, RoundingMode.HALF_UP);
    }

    private void syncOrderStatusFromExchanges(String orderId, String fallback) {
        List<FactExchange> exchanges = exchangeRepository.findByOrderId(orderId);
        if (exchanges.isEmpty()) return;
        List<String> ordered = List.of("접수", OrderStatus.PICKING_UP, OrderStatus.INSPECTION_PENDING, OrderStatus.EXCHANGE_PREPARING, OrderStatus.EXCHANGE_SHIPPING, OrderStatus.EXCHANGE_COMPLETED);
        String calculatedNext = exchanges.stream().map(FactExchange::getStatus)
                .filter(Objects::nonNull)
                .min(Comparator.comparingInt(s -> {
                    int idx = ordered.indexOf(s); return idx < 0 ? -1 : idx;
                })).orElse(fallback);
        if (exchanges.stream().allMatch(e -> OrderStatus.EXCHANGE_COMPLETED.equals(e.getStatus()))) calculatedNext = OrderStatus.EXCHANGE_COMPLETED;
        final String nextStatus = calculatedNext;
        orderRepository.findByOrderIdForUpdate(orderId).ifPresent(order -> {
            String previous = order.getStatus();
            if (!nextStatus.equals(previous)) {
                order.setStatus(nextStatus);
                orderRepository.save(order);
            }
            if (OrderStatus.EXCHANGE_COMPLETED.equals(nextStatus)) {
                // 교환 완료 주문의 판매 실적: 구매확정과 같은 공용 서비스(품목별 중복 방지·원가 보류 처리 동일).
                salesRecordingService.recordConfirmedOrder(order.getOrderId());
            }
        });
    }

    private static String sourceProductId(FactExchange e, FactSalesOrderItem item) {
        return e.getSourceProductId() != null ? e.getSourceProductId() : (item == null ? null : item.getProductId());
    }

    private AdminExchangeResponse toResponse(FactExchange e) {
        FactSalesOrderItem item = orderItemRepository.findById(e.getOrderItemSeq()).orElse(null);
        FactSalesOrder order = item == null ? null : orderRepository.findById(item.getOrderId()).orElse(null);
        String sourceProductId = sourceProductId(e, item);
        DimProduct source = sourceProductId == null ? null : productRepository.findById(sourceProductId).orElse(null);
        DimProduct target = productRepository.findById(e.getNewProductId()).orElse(null);
        return toResponse(e, item, order, source, target);
    }

    private AdminExchangeResponse toResponse(FactExchange e, FactSalesOrderItem item, FactSalesOrder order,
                                             DimProduct source, DimProduct target) {
        return new AdminExchangeResponse(
                e.getExchangeId(), item == null ? null : item.getOrderId(), order == null ? null : order.getCustomerId(),
                e.getOrderItemSeq(), sourceProductId(e, item),
                source == null ? (item == null ? null : item.getProductName()) : source.getProductName(),
                source == null ? (item == null ? null : item.getColor()) : source.getColor(),
                source == null ? (item == null ? null : item.getSize()) : source.getSize(),
                e.getNewProductId(), target == null ? null : target.getProductName(), target == null ? null : target.getColor(),
                target == null ? null : target.getSize(), e.getQty() == null && item != null ? item.getQty() : e.getQty(),
                e.getReason(), e.getClaimReasonCd(), null, e.getStatus() == null ? "접수" : e.getStatus(), e.getInspectionCondition(), e.getExchangeDate(),
                e.getCreatedAt(), e.getUpdatedAt());
    }
}
