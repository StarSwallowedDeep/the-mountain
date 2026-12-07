package com.themountain.api.scheduler;

import com.themountain.api.entity.FactExchange;
import com.themountain.api.repository.FactExchangeRepository;
import com.themountain.api.service.ExchangeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import com.themountain.api.service.support.OrderStatus;

/**
 * 교환 건을 자동으로 다음 단계로 진행한다.
 * 건마다 ExchangeService의 트랜잭션에서 처리하므로, 한 건이 실패해도 나머지 건의 처리 결과는 유지된다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ExchangeScheduler {
    private final FactExchangeRepository exchangeRepository;
    private final ExchangeService exchangeService;

    @Value("${return.scheduler.pickup-to-inspection-minutes:60}")
    private long pickupToInspectionMinutes;

    @Value("${delivery.scheduler.ready-to-shipping-minutes:30}")
    private long readyToShippingMinutes;

    @Value("${delivery.scheduler.shipping-to-delivered-minutes:60}")
    private long shippingToDeliveredMinutes;

    @Scheduled(fixedDelayString = "${delivery.scheduler.interval-ms:300000}")
    public void progressExchanges() {
        LocalDateTime now = LocalDateTime.now();

        // 기존 데이터에 남아 있는 접수 상태도 자동으로 수거 단계에 진입시킨다.
        move("접수", now, OrderStatus.PICKING_UP, now);
        move(OrderStatus.PICKING_UP, now.minusMinutes(pickupToInspectionMinutes), OrderStatus.INSPECTION_PENDING, now);

        List<FactExchange> readyToShip = exchangeRepository.findByStatusAndUpdatedAtBefore(
                OrderStatus.EXCHANGE_PREPARING, now.minusMinutes(readyToShippingMinutes));
        for (FactExchange exchange : readyToShip) {
            try {
                boolean shipped = exchangeService.shipExchangeProduct(exchange.getExchangeId(), now);
                if (!shipped) {
                    log.info("[ExchangeScheduler] 교환 #{} 대상 SKU 재고 부족 또는 판매 불가. 출고 대기", exchange.getExchangeId());
                }
            } catch (RuntimeException e) {
                log.warn("[ExchangeScheduler] 교환 #{} 출고 보류: {}", exchange.getExchangeId(), e.getMessage());
            }
        }

        move(OrderStatus.EXCHANGE_SHIPPING, now.minusMinutes(shippingToDeliveredMinutes), OrderStatus.EXCHANGE_COMPLETED, now);
    }

    private void move(String current, LocalDateTime threshold, String next, LocalDateTime now) {
        List<FactExchange> rows = exchangeRepository.findByStatusAndUpdatedAtBefore(current, threshold);
        for (FactExchange exchange : rows) {
            try {
                if (exchangeService.progressScheduledExchange(exchange.getExchangeId(), current, next, now)) {
                    log.info("[ExchangeScheduler] 교환 #{} {} → {}", exchange.getExchangeId(), current, next);
                }
            } catch (RuntimeException e) {
                log.warn("[ExchangeScheduler] 교환 #{} {} → {} 실패: {}", exchange.getExchangeId(), current, next, e.getMessage());
            }
        }
    }
}
