package com.themountain.api.service;

import com.themountain.api.dto.ValidationPatterns;
import com.themountain.api.dto.report.SupplierPerformanceCalcResponse;
import com.themountain.api.entity.MartSupplierPerformance;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.MartSupplierPerformanceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 공급업체 성과(mart_supplier_performance) 자동 집계. 월 귀속은 입고월이며 입고가 있는 공급업체마다 한 행을 만든다.
 * - 납기준수율(%) = 입고일 ≤ 발주의 납기 예정일인 입고 건수 ÷ 납기 예정일이 있는 입고 건수 × 100
 * - 평균 리드타임(일) = 입고일 − 발주일의 평균(정수로 반올림)
 * - 불량률(%) = 그 달 그 공급업체의 소재가 출고된 LOT 의 불량 수량 합 ÷ LOT 수량 합 × 100 (근사값)
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SupplierPerformanceService {

    private final MartSupplierPerformanceRepository repository;

    /** 같은 연월 행을 지우고 다시 만든다. 삭제와 입력은 한 트랜잭션이다. */
    @Transactional
    public SupplierPerformanceCalcResponse calculate(String yearMonthText) {
        YearMonth ym = parse(yearMonthText);
        if (ym.isAfter(YearMonth.now())) {
            throw BusinessRuleException.badRequest("아직 시작되지 않은 월은 계산할 수 없습니다.");
        }
        String key = ym.toString();
        LocalDate from = ym.atDay(1);
        LocalDate to = ym.plusMonths(1).atDay(1);

        // 집계는 DB 에서 GROUP BY 로 끝낸다. 결과는 공급업체 수만큼의 행이다.
        List<Object[]> receipts = repository.aggregateReceiptsBySupplier(from, to);
        Map<Long, Object[]> defects = new HashMap<>();
        for (Object[] row : repository.aggregateDefectsBySupplier(from, to)) {
            defects.put(num(row[0]), row);
        }

        repository.deleteByYearMonth(key);
        repository.flush();

        LocalDateTime now = LocalDateTime.now();
        long receiptCount = 0;
        long judgedCount = 0;
        for (Object[] row : receipts) {
            Long supplierId = num(row[0]);
            long count = num(row[1]);
            long judged = num(row[2]);
            long onTime = num(row[3]);
            receiptCount += count;
            judgedCount += judged;

            MartSupplierPerformance perf = new MartSupplierPerformance();
            perf.setSupplierId(supplierId);
            perf.setYearMonth(key);
            // 납기 예정일이 있는 입고가 하나도 없으면 납기준수율은 모름(null). 0% 와 구분한다.
            perf.setOnTimeRate(judged == 0 ? null : percent(onTime, judged));
            if (row[4] != null) {
                perf.setAvgLeadTimeDays(new BigDecimal(String.valueOf(row[4])).setScale(0, RoundingMode.HALF_UP).intValue());
            }
            // 소재 출고 LOT 가 없거나 LOT 수량 합이 0 이면 불량률은 모름(null).
            Object[] defect = defects.get(supplierId);
            if (defect != null && num(defect[1]) > 0) {
                perf.setDefectRate(percent(num(defect[2]), num(defect[1])));
            }
            perf.setCreatedAt(now);
            perf.setUpdatedAt(now);
            repository.save(perf);
        }

        log.info("[SupplierPerformance] {} 행 {}건, 입고 {}건 (납기 예정일 없음 {}건)",
                key, receipts.size(), receiptCount, receiptCount - judgedCount);

        return SupplierPerformanceCalcResponse.builder()
                .yearMonth(key)
                .rowCount(receipts.size())
                .receiptCount(receiptCount)
                .undatedReceiptCount(receiptCount - judgedCount)
                .build();
    }

    private static BigDecimal percent(long part, long whole) {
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
