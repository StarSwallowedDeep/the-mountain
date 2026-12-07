package com.themountain.api.scheduler;

import com.themountain.api.service.InventorySnapshotService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/** 재고 스냅샷 월간 자동 생성 (매월 1일 00:20, 전월 말일 기준) */
@Slf4j
@Component
@RequiredArgsConstructor
public class InventorySnapshotScheduler {

    private final InventorySnapshotService snapshotService;

    @Scheduled(cron = "0 20 0 1 * *", zone = "Asia/Seoul")
    public void snapshotPreviousMonthEnd() {
        LocalDate monthEnd = LocalDate.now().minusDays(1);
        log.info("[InventorySnapshotScheduler] {} 재고 스냅샷 시작", monthEnd);
        try {
            var result = snapshotService.generate(monthEnd.toString());
            log.info("[InventorySnapshotScheduler] {} 완료: {}건, 수량 합계 {}",
                    monthEnd, result.getRowCount(), result.getTotalQty());
        } catch (Exception e) {
            log.error("[InventorySnapshotScheduler] {} 스냅샷 실패", monthEnd, e);
        }
    }
}