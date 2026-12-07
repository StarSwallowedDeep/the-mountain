package com.themountain.api.service;

import com.themountain.api.dto.ValidationPatterns;
import com.themountain.api.dto.report.FactoryPerformanceCalcResponse;
import com.themountain.api.entity.MartFactoryPerformance;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.MartFactoryPerformanceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

/**
 * 공장 성과(mart_factory_performance) 자동 집계. 월 귀속은 생산 주문일이며 그 달에 생산 주문(취소 제외)이 있는 공장마다 한 행을 만든다.
 * - 계획 수량 = 그 달 주문일인 생산 주문의 주문 수량 합
 * - 실적 수량 = 그 주문들의 완료된 LOT 수량 합
 * - 생산수율(%) = 실적 수량 ÷ 계획 수량 × 100
 * - 불량률(%) = 그 완료된 LOT 의 생산 불량 수량 합 ÷ 실적 수량 × 100 (실적 수량이 0이면 비어 있음)
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FactoryPerformanceService {

    private static final String ORDER_CANCELED = "취소";

    private final MartFactoryPerformanceRepository repository;

    /** 같은 연월 행을 지우고 다시 만든다. 삭제와 입력은 한 트랜잭션이다. */
    @Transactional
    public FactoryPerformanceCalcResponse calculate(String yearMonthText) {
        YearMonth ym = parse(yearMonthText);
        if (ym.isAfter(YearMonth.now())) {
            throw BusinessRuleException.badRequest("아직 시작되지 않은 월은 계산할 수 없습니다.");
        }
        String key = ym.toString();

        // 집계는 DB 에서 GROUP BY 로 끝낸다. 결과는 공장 수만큼의 행이다.
        List<Object[]> rows = repository.aggregateByFactory(ym.atDay(1), ym.plusMonths(1).atDay(1), ORDER_CANCELED);

        repository.deleteByYearMonth(key);
        repository.flush();

        LocalDateTime now = LocalDateTime.now();
        long noActual = 0;
        for (Object[] row : rows) {
            long planned = num(row[1]);
            long actual = num(row[2]);
            long defect = num(row[3]);

            MartFactoryPerformance perf = new MartFactoryPerformance();
            perf.setFactoryId(num(row[0]));
            perf.setYearMonth(key);
            perf.setPlannedQty((int) planned);
            perf.setActualQty((int) actual);
            perf.setYieldRate(percent(actual, planned));
            // 완료된 LOT 가 없으면 불량률은 모름(null). 0% 와 구분한다.
            if (actual > 0) {
                perf.setDefectRate(percent(defect, actual));
            } else {
                noActual++;
            }
            perf.setCreatedAt(now);
            perf.setUpdatedAt(now);
            repository.save(perf);
        }

        log.info("[FactoryPerformance] {} 행 {}건 (완료 LOT 없음 {}곳)", key, rows.size(), noActual);

        return FactoryPerformanceCalcResponse.builder()
                .yearMonth(key)
                .rowCount(rows.size())
                .noActualCount(noActual)
                .build();
    }

    private static BigDecimal percent(long part, long whole) {
        if (whole == 0) return BigDecimal.ZERO;
        return BigDecimal.valueOf(part).multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(whole), 2, RoundingMode.HALF_UP);
    }

    private static long num(Object value) {
        return value == null ? 0L : ((Number) value).longValue();
    }

    private YearMonth parse(String text) {
        if (text == null || text.isBlank()) {
            throw BusinessRuleException.badRequest("계산할 연월(YYYY-MM)이 필요합니다.");
        }
        String trimmed = text.trim();
        if (!trimmed.matches(ValidationPatterns.YEAR_MONTH)) {
            throw BusinessRuleException.badRequest("연월 형식이 올바르지 않습니다. (예: 2026-05)");
        }
        return YearMonth.parse(trimmed);
    }
}
