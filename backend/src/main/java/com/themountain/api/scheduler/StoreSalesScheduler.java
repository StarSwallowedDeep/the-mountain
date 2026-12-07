package com.themountain.api.scheduler;

import com.themountain.api.service.StoreSalesAggregationService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * 매일 새벽 1시 전일 매장 매출 집계
 * fact_sales(storeId 있는 오프라인 매출) → mart_store_sales. 집계는 StoreSalesAggregationService 가 한다.
 */
@Component
@RequiredArgsConstructor
public class StoreSalesScheduler {

    private final StoreSalesAggregationService aggregationService;

    @Scheduled(cron = "0 0 1 * * *")
    public void aggregatePreviousDayStoreSales() {
        aggregationService.calculate(LocalDate.now().minusDays(1));
    }
}