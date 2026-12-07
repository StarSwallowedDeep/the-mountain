package com.themountain.api.scheduler;

import com.themountain.api.service.SalesPlanningAggregationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.YearMonth;

/**
 * 월간 영업 성과 집계 배치
 * 매월 1일 새벽 3시 전월 데이터 집계 (목표 달성률 + 담당자 성과). 집계는 SalesPlanningAggregationService 가 한다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SalesPlanningScheduler {

    private final SalesPlanningAggregationService aggregationService;

    @Scheduled(cron = "0 0 3 1 * *")
    public void aggregatePreviousMonth() {
        YearMonth previous = YearMonth.now().minusMonths(1);
        log.info("[SalesPlanningScheduler] {} 집계 시작", previous);
        aggregationService.calculate(previous);
        log.info("[SalesPlanningScheduler] {} 집계 완료", previous);
    }
}