package com.themountain.api.service;

import com.themountain.api.dto.ValidationPatterns;
import com.themountain.api.dto.report.SalesPerformanceCalcResponse;
import com.themountain.api.entity.DimChannel;
import com.themountain.api.entity.DimSalesOrg;
import com.themountain.api.entity.MartQuotaAchievement;
import com.themountain.api.entity.MartSalesRepPerformance;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.DimChannelRepository;
import com.themountain.api.repository.DimSalesOrgRepository;
import com.themountain.api.repository.FactSalesPlanRepository;
import com.themountain.api.repository.FactSalesRepository;
import com.themountain.api.repository.MartQuotaAchievementRepository;
import com.themountain.api.repository.MartSalesRepPerformanceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * 월간 영업 성과 집계: mart_quota_achievement(영업조직별 목표 달성률), mart_sales_rep_performance(담당자별 채널 매출).
 * 영업조직·채널 한 건씩 별도 트랜잭션(해당 건의 삭제+입력이 한 단위)이라 한 건 실패가 나머지를 막지 않는다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SalesPlanningAggregationService {

    private final DimChannelRepository channelRepository;
    private final DimSalesOrgRepository salesOrgRepository;
    private final FactSalesPlanRepository salesPlanRepository;
    private final FactSalesRepository salesRepository;
    private final MartQuotaAchievementRepository quotaRepository;
    private final MartSalesRepPerformanceRepository repPerfRepository;
    private final TransactionTemplate transactionTemplate;

    public SalesPerformanceCalcResponse calculate(String yearMonthText) {
        YearMonth ym = parse(yearMonthText);
        if (ym.isAfter(YearMonth.now())) {
            throw BusinessRuleException.badRequest("아직 시작되지 않은 월은 계산할 수 없습니다.");
        }
        return calculate(ym);
    }

    public SalesPerformanceCalcResponse calculate(YearMonth ym) {
        int year = ym.getYear();
        int month = ym.getMonthValue();
        String yearMonth = ym.toString();
        LocalDateTime now = LocalDateTime.now();

        List<Object[]> actualRows = salesRepository.aggregateByChannelAndYearMonth(year, month);
        AtomicInteger quotaRows = new AtomicInteger();
        AtomicInteger repRows = new AtomicInteger();
        int excludedOrgs = aggregateQuotaAchievement(year, month, yearMonth, now, actualRows, quotaRows);
        int excludedChannels = aggregateRepPerformance(yearMonth, now, actualRows, repRows);

        log.info("[SalesPlanningAggregation] {} 목표 달성률 {}건, 담당자 성과 {}건, 제외 조직 {}건, 제외 채널 {}건",
                yearMonth, quotaRows.get(), repRows.get(), excludedOrgs, excludedChannels);
        return new SalesPerformanceCalcResponse(yearMonth, quotaRows.get(), repRows.get(), excludedOrgs, excludedChannels);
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

    /** 반환값: 실패해서 제외된 영업조직 수 */
    private int aggregateQuotaAchievement(int year, int month, String yearMonth, LocalDateTime now,
                                          List<Object[]> actualRows, AtomicInteger saved) {
        Map<String, BigDecimal> actualByChannel = actualRows.stream()
                .collect(Collectors.toMap(r -> (String) r[0], r -> (BigDecimal) r[1]));
        Map<String, Long> channelToOrg = channelRepository.findAll().stream()
                .filter(c -> c.getSalesOrgId() != null)
                .collect(Collectors.toMap(DimChannel::getChannelId, DimChannel::getSalesOrgId));

        int failed = 0;
        for (DimSalesOrg org : salesOrgRepository.findAll()) {
            try {
                transactionTemplate.executeWithoutResult(status -> {
                    if (aggregateOrg(org, year, month, yearMonth, now, actualByChannel, channelToOrg)) {
                        saved.incrementAndGet();
                    }
                });
            } catch (Exception e) {
                failed++;
                log.warn("[SalesPlanningAggregation] 목표 달성률 집계 실패 salesOrgId={}, yearMonth={}: {}",
                        org.getSalesOrgId(), yearMonth, e.getClass().getSimpleName());
            }
        }
        return failed;
    }

    private boolean aggregateOrg(DimSalesOrg org, int year, int month, String yearMonth, LocalDateTime now,
                                 Map<String, BigDecimal> actualByChannel, Map<String, Long> channelToOrg) {
        quotaRepository.deleteByYearMonthAndSalesOrgId(yearMonth, org.getSalesOrgId());

        BigDecimal target = salesPlanRepository.sumTargetBySalesOrgAndYearMonth(org.getSalesOrgId(), year, month);
        if (target == null || target.compareTo(BigDecimal.ZERO) == 0) return false;

        BigDecimal actual = channelToOrg.entrySet().stream()
                .filter(e -> org.getSalesOrgId().equals(e.getValue()))
                .map(e -> actualByChannel.getOrDefault(e.getKey(), BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal rate = actual.divide(target, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100));

        MartQuotaAchievement qa = new MartQuotaAchievement();
        qa.setYearMonth(yearMonth);
        qa.setSalesOrgId(org.getSalesOrgId());
        qa.setTargetAmount(target);
        qa.setActualAmount(actual);
        qa.setAchievementRate(rate);
        qa.setCreatedAt(now);
        qa.setUpdatedAt(now);
        quotaRepository.save(qa);
        return true;
    }

    /** 반환값: 실패해서 제외된 채널 수 */
    private int aggregateRepPerformance(String yearMonth, LocalDateTime now, List<Object[]> rows, AtomicInteger saved) {
        int failed = 0;
        for (Object[] row : rows) {
            String channelId = (String) row[0];
            BigDecimal salesAmount = (BigDecimal) row[1];
            try {
                transactionTemplate.executeWithoutResult(status -> {
                    if (aggregateChannel(channelId, salesAmount, yearMonth, now)) {
                        saved.incrementAndGet();
                    }
                });
            } catch (Exception e) {
                failed++;
                log.warn("[SalesPlanningAggregation] 담당자 성과 집계 실패 channelId={}, yearMonth={}: {}",
                        channelId, yearMonth, e.getClass().getSimpleName());
            }
        }
        return failed;
    }

    private boolean aggregateChannel(String channelId, BigDecimal salesAmount, String yearMonth, LocalDateTime now) {
        repPerfRepository.deleteByYearMonthAndAssignedChannelId(yearMonth, channelId);

        DimChannel channel = channelRepository.findById(channelId).orElse(null);
        if (channel == null || channel.getSalesOrgId() == null) return false;
        DimSalesOrg org = salesOrgRepository.findById(channel.getSalesOrgId()).orElse(null);
        if (org == null) return false;

        MartSalesRepPerformance perf = new MartSalesRepPerformance();
        perf.setEmployeeId(org.getManagerEmployeeId());
        perf.setYearMonth(yearMonth);
        perf.setAssignedChannelId(channelId);
        perf.setSalesAmount(salesAmount);
        perf.setCreatedAt(now);
        perf.setUpdatedAt(now);
        repPerfRepository.save(perf);
        return true;
    }
}