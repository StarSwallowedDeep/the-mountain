package com.themountain.api.service;

import com.themountain.api.dto.report.BudgetActualCalcResponse;
import com.themountain.api.entity.MartBudgetActual;
import com.themountain.api.entity.MartBudgetVsActual;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.FactBudgetRepository;
import com.themountain.api.repository.FactExpenseRepository;
import com.themountain.api.repository.MartBudgetActualRepository;
import com.themountain.api.repository.MartBudgetVsActualRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 예산 실적(mart_budget_actual)과 예산 대비 실적(mart_budget_vs_actual) 연도 단위 집계. */
@Slf4j
@Service
@RequiredArgsConstructor
public class BudgetAggregationService {

    private static final Map<String, String> CATEGORY_BY_PREFIX = Map.of(
            "REV", "매출",
            "COGS", "원가",
            "LABOR", "인건비",
            "MKT", "마케팅비",
            "GEN", "판관비");

    private final FactExpenseRepository expenseRepository;
    private final FactBudgetRepository budgetRepository;
    private final MartBudgetActualRepository budgetActualRepository;
    private final MartBudgetVsActualRepository budgetVsActualRepository;

    /** 같은 연도 행을 지우고 다시 만든다. 두 마트의 삭제와 입력은 한 트랜잭션이다. */
    @Transactional
    public BudgetActualCalcResponse calculate(int fiscalYear) {
        if (fiscalYear < 2000 || fiscalYear > Year.now().getValue() + 1) {
            throw BusinessRuleException.badRequest("회계연도는 2000년부터 내년까지만 계산할 수 있습니다.");
        }
        LocalDateTime now = LocalDateTime.now();
        int actualRows = aggregateBudgetActual(fiscalYear, now);
        int vsRows = aggregateBudgetVsActual(fiscalYear, now);
        log.info("[BudgetAggregation] {}년 예산 실적 {}건, 예산 대비 실적 {}건", fiscalYear, actualRows, vsRows);
        return new BudgetActualCalcResponse(fiscalYear, actualRows, vsRows);
    }

    private int aggregateBudgetActual(int year, LocalDateTime now) {
        budgetActualRepository.deleteByFiscalYear(year);

        List<Object[]> rows = expenseRepository.aggregateByOrgAndAccount(year);
        for (Object[] row : rows) {
            MartBudgetActual ba = new MartBudgetActual();
            ba.setFiscalYear(year);
            ba.setOrgId(row[0] == null ? null : ((Number) row[0]).longValue());
            ba.setAccountId((String) row[1]);
            ba.setActualAmount((BigDecimal) row[2]);
            ba.setCreatedAt(now);
            ba.setUpdatedAt(now);
            budgetActualRepository.save(ba);
        }
        return rows.size();
    }

    private int aggregateBudgetVsActual(int year, LocalDateTime now) {
        budgetVsActualRepository.deleteByFiscalYear(year);

        Map<String, BigDecimal> planned = new HashMap<>();
        for (Object[] row : budgetRepository.aggregateByAccountAndYear(year)) {
            planned.put((String) row[0], (BigDecimal) row[1]);
        }
        Map<String, BigDecimal> actual = new HashMap<>();
        for (Object[] row : expenseRepository.aggregateByAccountAndYear(year)) {
            actual.put((String) row[0], (BigDecimal) row[1]);
        }

        int count = 0;
        for (Map.Entry<String, BigDecimal> e : planned.entrySet()) {
            String accountId = e.getKey();
            String category = CATEGORY_BY_PREFIX.entrySet().stream()
                    .filter(c -> accountId.startsWith(c.getKey()))
                    .map(Map.Entry::getValue)
                    .findFirst()
                    .orElse("기타");

            MartBudgetVsActual bva = new MartBudgetVsActual();
            bva.setFiscalYear(year);
            bva.setCategory(category);
            bva.setPlannedAmount(e.getValue());
            bva.setActualAmount(actual.getOrDefault(accountId, BigDecimal.ZERO));
            bva.setCreatedAt(now);
            bva.setUpdatedAt(now);
            budgetVsActualRepository.save(bva);
            count++;
        }
        return count;
    }
}