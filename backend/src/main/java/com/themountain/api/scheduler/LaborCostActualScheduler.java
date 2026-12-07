package com.themountain.api.scheduler;

import com.themountain.api.service.LaborCostActualService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.YearMonth;

/** 인건비 실적 월간 자동 계산 (매월 1일 새벽 3시, 전월 기준) */
@Slf4j
@Component
@RequiredArgsConstructor
public class LaborCostActualScheduler {

    private final LaborCostActualService laborCostActualService;

    @Scheduled(cron = "0 0 3 1 * *")
    public void calculatePreviousMonth() {
        String yearMonth = YearMonth.now().minusMonths(1).toString();
        log.info("[LaborCostActualScheduler] {} 인건비 실적 계산 시작", yearMonth);
        try {
            var result = laborCostActualService.calculate(yearMonth);
            log.info("[LaborCostActualScheduler] {} 완료: 직원 {}명, {}건, 합계 {}",
                    yearMonth, result.getEmployeeCount(), result.getRowCount(), result.getTotalAmount());
        } catch (Exception e) {
            log.error("[LaborCostActualScheduler] {} 계산 실패", yearMonth, e);
        }
    }
}
