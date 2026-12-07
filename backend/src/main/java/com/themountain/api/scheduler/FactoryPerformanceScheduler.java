package com.themountain.api.scheduler;

import com.themountain.api.service.FactoryPerformanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.YearMonth;

/** 공장 성과 월간 자동 계산 (매월 2일 04:45, 전월분). 메서드 전체에 트랜잭션을 걸지 않고 서비스의 트랜잭션에 맡긴다. */
@Slf4j
@Component
@RequiredArgsConstructor
public class FactoryPerformanceScheduler {

    private final FactoryPerformanceService service;

    @Scheduled(cron = "0 45 4 2 * *", zone = "Asia/Seoul")
    public void calculatePreviousMonth() {
        String yearMonth = YearMonth.now().minusMonths(1).toString();
        try {
            service.calculate(yearMonth);
        } catch (RuntimeException e) {
            log.error("[FactoryPerformanceScheduler] {} 공장 성과 계산 실패", yearMonth, e);
        }
    }
}
