package com.themountain.api.scheduler;

import com.themountain.api.service.HrHeadcountSnapshotService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/** 인원현황 스냅샷 월간 자동 생성 (매월 1일 00:10, 전월 말일 기준) */
@Slf4j
@Component
@RequiredArgsConstructor
public class HeadcountSnapshotScheduler {

    private final HrHeadcountSnapshotService snapshotService;

    @Scheduled(cron = "0 10 0 1 * *")
    public void snapshotPreviousMonthEnd() {
        LocalDate monthEnd = LocalDate.now().minusDays(1);
        log.info("[HeadcountSnapshotScheduler] {} 인원현황 스냅샷 시작", monthEnd);
        try {
            var result = snapshotService.generate(monthEnd.toString());
            log.info("[HeadcountSnapshotScheduler] {} 완료: 재직 {}명, {}건, 제외 {}명",
                    monthEnd, result.getEmployeeCount(), result.getGroupCount(), result.getExcludedCount());
        } catch (Exception e) {
            log.error("[HeadcountSnapshotScheduler] {} 스냅샷 실패", monthEnd, e);
        }
    }
}
