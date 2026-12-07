package com.themountain.api.scheduler;

import com.themountain.api.service.CustomerSegmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 주간 RFM 세그먼트 배치
 * 매주 월요일 새벽 2시 전체 활성 고객 세그먼트 재계산. 계산은 CustomerSegmentService 가 한다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CustomerScheduler {

    private final CustomerSegmentService segmentService;

    @Scheduled(cron = "0 0 2 * * MON")
    public void refreshCustomerSegments() {
        log.info("[CustomerScheduler] RFM 세그먼트 재계산 시작");
        segmentService.calculate();
    }
}