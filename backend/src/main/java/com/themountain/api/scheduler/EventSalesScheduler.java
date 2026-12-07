package com.themountain.api.scheduler;

import com.themountain.api.service.AdminEventsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * 매일 새벽 2시에 진행 중이거나 어제 끝난 이벤트의 매출(mart_event_sales)을 다시 집계한다.
 * 이벤트마다 별도 트랜잭션이라 한 건이 실패해도 나머지는 처리된다. 수동 집계 버튼은 그대로 쓸 수 있다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EventSalesScheduler {

    private final AdminEventsService adminEventsService;

    @Scheduled(cron = "0 0 2 * * *")
    public void aggregateRunningEvents() {
        for (Long eventId : adminEventsService.runningEventIds(LocalDate.now())) {
            try {
                adminEventsService.aggregateEventSales(eventId);
            } catch (RuntimeException e) {
                log.warn("[EventSalesScheduler] 이벤트 매출 집계 실패 eventId={} 사유={}", eventId, e.getMessage());
            }
        }
        log.info("[EventSalesScheduler] 진행 중 이벤트 매출 재집계 완료");
    }
}
