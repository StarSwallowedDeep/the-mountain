package com.themountain.api.scheduler;

import com.themountain.api.service.BudgetAggregationService;
import com.themountain.api.service.ProfitLossService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.YearMonth;

/**
 * 월간 재무 mart 집계 배치 (매월 2일 새벽 4시)
 * - mart_budget_actual, mart_budget_vs_actual: BudgetAggregationService 가 연도 단위로 집계(전월이 속한 연도)
 * - mart_profit_loss: ProfitLossService 가 확정 전표로 계산한다(같은 시각, 별도 트랜잭션).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FinanceScheduler {

    private final BudgetAggregationService budgetAggregationService;
    private final ProfitLossService profitLossService;

    @Scheduled(cron = "0 0 4 2 * *")
    public void aggregateFinanceMarts() {
        int year = YearMonth.now().minusMonths(1).getYear();
        log.info("[FinanceScheduler] {}년 재무 집계 시작", year);
        budgetAggregationService.calculate(year);
        log.info("[FinanceScheduler] {}년 재무 집계 완료", year);
    }

    // 손익계산서: 전월분을 확정 전표로 계산한다. 위 예산 집계와 트랜잭션을 분리해 한쪽 실패가 다른 쪽을 되돌리지 않게 한다.
    @Scheduled(cron = "0 0 4 2 * *")
    public void calculateProfitLoss() {
        String yearMonth = YearMonth.now().minusMonths(1).toString();
        try {
            profitLossService.calculate(yearMonth);
        } catch (RuntimeException e) {
            log.error("[FinanceScheduler] {} 손익계산서 계산 실패", yearMonth, e);
        }
    }
}