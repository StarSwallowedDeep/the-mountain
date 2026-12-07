package com.themountain.api.service;

import com.themountain.api.dto.ValidationPatterns;
import com.themountain.api.dto.report.ProfitLossCalcResponse;
import com.themountain.api.entity.MartProfitLoss;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.FactJournalEntryRepository;
import com.themountain.api.repository.MartProfitLossRepository;
import com.themountain.api.service.support.ProfitLossAccountRules;
import com.themountain.api.service.support.ProfitLossAccountRules.Item;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * 손익계산서(mart_profit_loss) 자동 집계.
 * 원천은 '확정' 전표의 분개이며, 전표 일자가 해당 월인 것만 쓴다. 계정 분류는 {@link ProfitLossAccountRules}.
 * 행은 (연월, 조직) 단위 + 전사 합계(orgId=null). 조직은 전표의 비용센터에서 유도하고,
 * 비용센터가 없어 조직을 모르는 분개는 전사 합계에만 들어간다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProfitLossService {

    private static final String STATUS_CONFIRMED = "확정";

    private final FactJournalEntryRepository entryRepository;
    private final MartProfitLossRepository profitLossRepository;

    /** 같은 연월 행을 지우고 다시 만든다. 삭제와 입력은 한 트랜잭션이다. */
    @Transactional
    public ProfitLossCalcResponse calculate(String yearMonthText) {
        YearMonth ym = parse(yearMonthText);
        if (ym.isAfter(YearMonth.now())) {
            throw BusinessRuleException.badRequest("아직 시작되지 않은 월은 계산할 수 없습니다.");
        }
        String key = ym.toString();

        Totals company = new Totals();
        Map<Long, Totals> byOrg = new TreeMap<>();
        long excludedCount = 0;
        long unclassifiedCount = 0;
        BigDecimal excludedAmount = BigDecimal.ZERO;

        List<Object[]> rows = entryRepository.aggregateConfirmedByOrgAndAccount(
                STATUS_CONFIRMED, ym.atDay(1), ym.atEndOfMonth());
        for (Object[] row : rows) {
            Long orgId = row[0] == null ? null : ((Number) row[0]).longValue();
            String accountType = (String) row[2];
            long count = ((Number) row[4]).longValue();
            BigDecimal debit = row[5] == null ? BigDecimal.ZERO : (BigDecimal) row[5];
            BigDecimal credit = row[6] == null ? BigDecimal.ZERO : (BigDecimal) row[6];

            Item item = ProfitLossAccountRules.classify(accountType, (String) row[3], (String) row[1]);
            if (item == null) {
                excludedCount += count;
                excludedAmount = excludedAmount.add(debit).add(credit);
                if (!ProfitLossAccountRules.isBalanceSheetType(accountType)) unclassifiedCount += count;
                continue;
            }
            // 수익 항목은 대변이 늘리는 쪽, 비용 항목은 차변이 늘리는 쪽이다.
            BigDecimal amount = (item == Item.REVENUE || item == Item.NON_OPERATING_INCOME)
                    ? credit.subtract(debit) : debit.subtract(credit);
            company.add(item, amount);
            if (orgId != null) byOrg.computeIfAbsent(orgId, k -> new Totals()).add(item, amount);
        }

        profitLossRepository.deleteByYearMonth(key);
        profitLossRepository.flush();

        int rowCount = 0;
        LocalDateTime now = LocalDateTime.now();
        if (company.hasAny) {
            profitLossRepository.save(toEntity(key, null, company, now));
            rowCount++;
            for (Map.Entry<Long, Totals> e : byOrg.entrySet()) {
                profitLossRepository.save(toEntity(key, e.getKey(), e.getValue(), now));
                rowCount++;
            }
        }

        log.info("[ProfitLoss] {} 행 {}건, 매출 {}, 제외 분개 {}건 (분류 없음 {}건)",
                key, rowCount, company.revenue, excludedCount, unclassifiedCount);

        return ProfitLossCalcResponse.builder()
                .yearMonth(key)
                .rowCount(rowCount)
                .totalRevenue(company.revenue)
                .totalNetIncome(company.netIncome())
                .excludedEntryCount(excludedCount)
                .excludedAmount(excludedAmount)
                .unclassifiedEntryCount(unclassifiedCount)
                .build();
    }

    private MartProfitLoss toEntity(String yearMonth, Long orgId, Totals t, LocalDateTime now) {
        MartProfitLoss pl = new MartProfitLoss();
        pl.setYearMonth(yearMonth);
        pl.setOrgId(orgId);
        pl.setRevenue(t.revenue);
        pl.setCogs(t.cogs);
        pl.setSga(t.sga);
        pl.setOperatingProfit(t.operatingProfit());
        pl.setNonOperatingIncome(t.nonOperatingIncome);
        pl.setNonOperatingExpense(t.nonOperatingExpense);
        pl.setIncomeTax(t.incomeTax);
        pl.setNetIncome(t.netIncome());
        pl.setCreatedAt(now);
        pl.setUpdatedAt(now);
        return pl;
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

    private static final class Totals {
        BigDecimal revenue = BigDecimal.ZERO;
        BigDecimal cogs = BigDecimal.ZERO;
        BigDecimal sga = BigDecimal.ZERO;
        BigDecimal nonOperatingIncome = BigDecimal.ZERO;
        BigDecimal nonOperatingExpense = BigDecimal.ZERO;
        BigDecimal incomeTax = BigDecimal.ZERO;
        boolean hasAny;

        void add(Item item, BigDecimal amount) {
            hasAny = true;
            switch (item) {
                case REVENUE -> revenue = revenue.add(amount);
                case COGS -> cogs = cogs.add(amount);
                case SGA -> sga = sga.add(amount);
                case NON_OPERATING_INCOME -> nonOperatingIncome = nonOperatingIncome.add(amount);
                case NON_OPERATING_EXPENSE -> nonOperatingExpense = nonOperatingExpense.add(amount);
                case INCOME_TAX -> incomeTax = incomeTax.add(amount);
            }
        }

        BigDecimal operatingProfit() {
            return revenue.subtract(cogs).subtract(sga);
        }

        BigDecimal netIncome() {
            return operatingProfit().add(nonOperatingIncome).subtract(nonOperatingExpense).subtract(incomeTax);
        }
    }
}
