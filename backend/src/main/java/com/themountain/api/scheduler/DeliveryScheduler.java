package com.themountain.api.scheduler;

import com.themountain.api.entity.FactDelivery;
import com.themountain.api.entity.FactSalesOrder;
import com.themountain.api.entity.FactSalesOrderItem;
import com.themountain.api.entity.FactStockOut;
import com.themountain.api.entity.FactReturn;
import com.themountain.api.repository.FactDeliveryRepository;
import com.themountain.api.repository.FactSalesOrderItemRepository;
import com.themountain.api.repository.FactSalesOrderRepository;
import com.themountain.api.repository.FactStockOutRepository;
import com.themountain.api.repository.FactReturnRepository;
import com.themountain.api.repository.FactInventoryTransactionRepository;
import com.themountain.api.service.InventoryService;
import com.themountain.api.service.DeliveryAutomationService;
import com.themountain.api.service.OrderStatusHistoryService;
import com.themountain.api.service.PointService;
import com.themountain.api.service.SalesRecordingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;
import java.util.function.Function;
import com.themountain.api.service.support.OrderStatus;
import com.themountain.api.service.support.ChannelDefaults;

/**
 * 배송·반품 수거·자동 구매확정을 시뮬레이션한다.
 * 건마다 별도 트랜잭션으로 처리해 한 건의 실패가 같은 실행의 다른 건을 롤백시키지 않게 한다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DeliveryScheduler {

    private final FactDeliveryRepository deliveryRepository;
    private final DeliveryAutomationService deliveryAutomationService;
    private final FactSalesOrderRepository orderRepository;
    private final FactSalesOrderItemRepository orderItemRepository;
    private final SalesRecordingService salesRecordingService;
    private final OrderStatusHistoryService orderStatusHistoryService;
    private final FactStockOutRepository stockOutRepository;
    private final FactReturnRepository returnRepository;
    private final FactInventoryTransactionRepository inventoryTransactionRepository;
    private final InventoryService inventoryService;
    private final PointService pointService;
    private final TransactionTemplate transactionTemplate;

    private static final String CHANNEL_ID = ChannelDefaults.ONLINE;

    @Value("${delivery.scheduler.ready-to-shipping-minutes:30}")
    private long readyToShippingMinutes;

    @Value("${delivery.scheduler.shipping-to-delivered-minutes:60}")
    private long shippingToDeliveredMinutes;

    @Value("${delivery.scheduler.delivered-to-confirmed-minutes:1440}")
    private long deliveredToConfirmedMinutes; // 기본 1일(1440분)

    @Value("${return.scheduler.accepted-to-pickup-minutes:30}")
    private long returnAcceptedToPickupMinutes;

    @Value("${return.scheduler.pickup-to-inspection-minutes:60}")
    private long returnPickupToInspectionMinutes;

    @Scheduled(fixedDelayString = "${delivery.scheduler.interval-ms:300000}")
    public void simulateDeliveryProgress() {
        LocalDateTime now = LocalDateTime.now();

        // 준비중 → 배송중
        // 교환 배송(EXCHANGE)은 ExchangeService 가 출고·완료 시점에 직접 처리하므로 일반 배송만 다룬다.
        eachInOwnTransaction("배송 시작", normalOnly(deliveryRepository.findByStatusAndUpdatedAtBefore(
                "준비중", now.minusMinutes(readyToShippingMinutes))), FactDelivery::getDeliveryId,
                delivery -> startShipping(delivery, now));

        // 배송중 → 배송완료
        eachInOwnTransaction("배송 완료", normalOnly(deliveryRepository.findByStatusAndUpdatedAtBefore(
                OrderStatus.SHIPPING, now.minusMinutes(shippingToDeliveredMinutes))), FactDelivery::getDeliveryId,
                delivery -> completeDelivery(delivery, now));

        // 반품 접수 → 수거중 (실제 택배사 연동이 없어 스케줄러로 수거를 시뮬레이션)
        eachInOwnTransaction("반품 수거", returnRepository.findByStatusAndUpdatedAtBefore(
                "접수", now.minusMinutes(returnAcceptedToPickupMinutes)), FactReturn::getReturnId,
                ret -> moveReturn(ret.getReturnId(), "접수", OrderStatus.PICKING_UP));

        // 수거중 → 검수대기. 실제 재고 복구와 환불은 관리자가 검수 결과를 확정할 때 처리한다.
        eachInOwnTransaction("반품 검수대기", returnRepository.findByStatusAndUpdatedAtBefore(
                OrderStatus.PICKING_UP, now.minusMinutes(returnPickupToInspectionMinutes)), FactReturn::getReturnId,
                ret -> moveReturn(ret.getReturnId(), OrderStatus.PICKING_UP, OrderStatus.INSPECTION_PENDING));

        // 배송완료 → 구매확정 (1일 후 자동) + fact_sales 집계
        eachInOwnTransaction("자동 구매확정", orderRepository.findByStatusAndUpdatedAtBefore(
                OrderStatus.DELIVERED, now.minusMinutes(deliveredToConfirmedMinutes)), FactSalesOrder::getOrderId,
                order -> autoConfirm(order.getOrderId(), OrderStatus.DELIVERED, now));

        // 교환완료 → 구매확정 (교환완료 시각부터 동일하게 1일 후 자동)
        // 교환 완료 시 매출이 이미 기록됐을 수 있으므로 SalesRecordingService 의 품목별 중복 방지가 막는다.
        eachInOwnTransaction("교환 주문 자동 구매확정", orderRepository.findByStatusAndUpdatedAtBefore(
                OrderStatus.EXCHANGE_COMPLETED, now.minusMinutes(deliveredToConfirmedMinutes)), FactSalesOrder::getOrderId,
                order -> autoConfirm(order.getOrderId(), OrderStatus.EXCHANGE_COMPLETED, now));

        // 수동 구매확정은 상태가 이미 '구매확정'이라 상태 전환 재시도가 없다. 원가 부재로 기록이 보류된 품목은
        // '구매확정인데 판매 실적이 없는 품목'을 주기적으로 다시 찾아 보충한다(자동·수동 경로 모두 동일하게 복구).
        eachInOwnTransaction("판매 실적 보충", orderRepository.findConfirmedWithUnrecordedSales(),
                FactSalesOrder::getOrderId, order -> backfillSales(order.getOrderId()));
    }

    private static List<FactDelivery> normalOnly(List<FactDelivery> rows) {
        return rows.stream().filter(d -> !DeliveryAutomationService.TYPE_EXCHANGE.equals(d.getDeliveryType())).toList();
    }

    private <T> void eachInOwnTransaction(String step, List<T> rows, Function<T, Object> idOf,
                                          Consumer<T> action) {
        for (T row : rows) {
            try {
                transactionTemplate.executeWithoutResult(status -> action.accept(row));
            } catch (RuntimeException e) {
                log.warn("[DeliveryScheduler] {} 실패 id={}: {}", step, idOf.apply(row), e.getMessage());
            }
        }
    }

    private void startShipping(FactDelivery delivery, LocalDateTime now) {
        FactSalesOrder order = orderRepository.findByOrderIdForUpdate(delivery.getOrderId()).orElse(null);
        if (order == null) return;
        if (OrderStatus.CANCELED.equals(order.getStatus())) {
            // 취소된 주문은 출고하지 않고, 다음 실행에서 다시 조회되지 않도록 배송도 취소 처리한다.
            delivery.setStatus("배송취소");
            deliveryRepository.save(delivery);
            log.info("[DeliveryScheduler] {} → 배송취소 (주문 취소)", delivery.getDeliveryId());
            return;
        }

        // 실제 택배사 연동이 없는 현재 환경에서는 배송중 전환을 출고 확정으로 간주한다.
        recordStockOut(order, now);

        changeOrderStatus(order, OrderStatus.PAID, OrderStatus.SHIPPING, now);

        // 택배사·운송장·출고일·'집화' 추적 행은 공용 서비스가 채운다(운송장 채번 잠금은 트랜잭션 끝쪽).
        deliveryAutomationService.startShipping(delivery, now);
        log.info("[DeliveryScheduler] {} → 배송중", delivery.getDeliveryId());
    }

    private void completeDelivery(FactDelivery delivery, LocalDateTime now) {
        deliveryAutomationService.completeDelivery(delivery, now);
        orderRepository.findByOrderIdForUpdate(delivery.getOrderId())
                .ifPresent(order -> changeOrderStatus(order, OrderStatus.SHIPPING, OrderStatus.DELIVERED, now));
        log.info("[DeliveryScheduler] {} → 배송완료", delivery.getDeliveryId());
    }

    private void moveReturn(Long returnId, String from, String to) {
        returnRepository.findByIdForUpdate(returnId)
                .filter(ret -> from.equals(ret.getStatus()))
                .ifPresent(ret -> {
                    ret.setStatus(to);
                    returnRepository.save(ret);
                    log.info("[DeliveryScheduler] 반품 {} → {}", returnId, to);
                });
    }

    private void autoConfirm(String orderId, String expectedStatus, LocalDateTime now) {
        // 고객의 수동 구매확정과 겹치지 않도록 주문을 잠근 뒤 상태를 다시 확인한다.
        FactSalesOrder order = orderRepository.findByOrderIdForUpdate(orderId).orElse(null);
        if (order == null || !changeOrderStatus(order, expectedStatus, OrderStatus.CONFIRMED, now)) return;
        salesRecordingService.recordConfirmedOrder(orderId);
        pointService.earnForConfirmedOrder(order);
        log.info("[DeliveryScheduler] 주문 {} {} → 구매확정 (자동)", orderId, expectedStatus);
    }

    private void backfillSales(String orderId) {
        // 판단과 기록 사이에 반품·교환 등으로 상태가 바뀔 수 있어 주문을 잠그고 상태를 다시 확인한다.
        FactSalesOrder order = orderRepository.findByOrderIdForUpdate(orderId).orElse(null);
        if (order == null || !OrderStatus.CONFIRMED.equals(order.getStatus())) return;
        salesRecordingService.recordConfirmedOrder(orderId);
    }


    /**
     * 주문이 기대한 상태일 때만 다음 상태로 바꾸고 이력을 남긴다.
     * 배송 중에 반품·교환·취소로 넘어간 주문의 상태를 덮어쓰지 않기 위함이다.
     */
    private boolean changeOrderStatus(FactSalesOrder order, String expectedStatus, String nextStatus, LocalDateTime now) {
        if (!expectedStatus.equals(order.getStatus())) return false;
        order.setStatus(nextStatus);
        orderRepository.save(order);
        orderStatusHistoryService.recordOrderStatusHist(order.getOrderId(), expectedStatus, nextStatus, "SYSTEM", null, now);
        return true;
    }

    /** 배송 시작 시 주문 상품별 출고와 재고 원장을 기록한다. 반복 실행/기존 기록으로 인한 중복을 방지한다. */
    private void recordStockOut(FactSalesOrder order, LocalDateTime now) {
        Map<String, Integer> qtyByProduct = new TreeMap<>();
        for (FactSalesOrderItem item : orderItemRepository.findByOrderId(order.getOrderId())) {
            qtyByProduct.merge(item.getProductId(), item.getQty(), Integer::sum);
        }

        for (Map.Entry<String, Integer> entry : qtyByProduct.entrySet()) {
            String productId = entry.getKey();
            int qty = entry.getValue();
            // 예약을 소비하고 예약했던 창고에서 출고한다. 예약 행이 없는 기존 주문은 기록된 출고 창고 또는 첫 판매용 창고를 쓴다.
            String reservedWarehouse = inventoryService.consumeReservation(order.getOrderId(), productId, now);
            String warehouseId = reservedWarehouse != null ? reservedWarehouse
                    : inventoryService.returnWarehouseId(order.getOrderId(), productId);

            boolean stockOutExists = stockOutRepository.existsByOrderIdAndProductId(order.getOrderId(), productId);
            boolean txnExists = inventoryTransactionRepository.existsByProductIdAndRefTypeAndRefIdAndTxnType(
                    productId, "주문", order.getOrderId(), "출고");

            // 기존 주문 데이터가 이미 있으면 중복 생성하지 않는다. 누락된 반대편 기록만 보완한다.
            if (!stockOutExists) {
                FactStockOut stockOut = new FactStockOut();
                stockOut.setProductId(productId);
                stockOut.setWarehouseId(warehouseId);
                stockOut.setQty(qty);
                stockOut.setDestType("채널출고");
                stockOut.setStockOutDate(LocalDate.now());
                stockOut.setOrderId(order.getOrderId());
                stockOut.setChannelId(CHANNEL_ID);
                stockOutRepository.save(stockOut);
                log.info("[DeliveryScheduler] 출고 orderId={} productId={} qty={}", order.getOrderId(), productId, qty);
            }

            if (!txnExists) {
                inventoryService.recordTxn(productId, warehouseId, "출고", -qty,
                        InventoryService.INV_NORMAL, "주문", order.getOrderId(), now);
            }
            inventoryService.syncStatus(productId);
        }
    }
}
