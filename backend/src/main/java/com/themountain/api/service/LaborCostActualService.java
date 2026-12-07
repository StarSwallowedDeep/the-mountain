package com.themountain.api.service;

import com.themountain.api.dto.hr.LaborCostActualCalcResponse;
import com.themountain.api.dto.hr.LaborCostFormulaResponse;
import com.themountain.api.entity.DimEmployee;
import com.themountain.api.entity.FactBenefit;
import com.themountain.api.entity.FactBonus;
import com.themountain.api.entity.FactLaborCostActual;
import com.themountain.api.entity.HistSalary;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.DimEmployeeRepository;
import com.themountain.api.repository.FactBenefitRepository;
import com.themountain.api.repository.FactBonusRepository;
import com.themountain.api.repository.FactLaborCostActualRepository;
import com.themountain.api.repository.HistSalaryRepository;
import com.themountain.api.service.support.SocialInsuranceRates;
import com.themountain.api.service.support.SocialInsuranceRates.Rates;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.Set;
import java.util.TreeSet;

/**
 * 월별·조직별 인건비 실적 자동 계산.
 * <ul>
 *   <li>급여: 일할 계산. 재직한 날마다 (그날 적용 연봉 ÷ 12 ÷ 해당 월 일수)를 합산한다. 입사일·퇴사일 당일도 재직으로 본다.</li>
 *   <li>상여: 해당 월 지급일(paid_date)의 상여 금액 합계</li>
 *   <li>복지비: 해당 월 사용일(used_date)의 복지 금액 합계</li>
 *   <li>4대보험: (급여 + 상여) × 사업주 부담 요율 합계. 복지비는 비과세로 보아 제외한다.</li>
 * </ul>
 * 조직은 직원의 현재 소속 조직을 쓴다(소속 변경 이력은 반영하지 않는다).
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LaborCostActualService {

    static final String SALARY_TYPE_BASE = "기본급";
    static final String COST_SALARY = "급여";
    static final String COST_BONUS = "상여";
    static final String COST_BENEFIT = "복지비";
    static final String COST_INSURANCE = "4대보험";
    private static final List<String> AUTO_COST_TYPES = List.of(COST_SALARY, COST_BONUS, COST_BENEFIT, COST_INSURANCE);

    private final DimEmployeeRepository employeeRepository;
    private final HistSalaryRepository salaryRepository;
    private final FactBonusRepository bonusRepository;
    private final FactBenefitRepository benefitRepository;
    private final FactLaborCostActualRepository actualRepository;

    @Transactional
    public LaborCostActualCalcResponse calculate(String yearMonthText) {
        YearMonth ym = parse(yearMonthText);
        if (ym.isAfter(YearMonth.now())) {
            throw BusinessRuleException.badRequest("아직 시작되지 않은 월은 계산할 수 없습니다.");
        }
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();
        int daysInMonth = ym.lengthOfMonth();

        List<DimEmployee> employees = employeeRepository.findEmployedBetween(start, end);
        Map<String, DimEmployee> employeeMap = new HashMap<>();
        for (DimEmployee e : employees) employeeMap.put(e.getEmployeeId(), e);

        Map<String, List<HistSalary>> salaryByEmployee = new HashMap<>();
        for (HistSalary s : salaryRepository.findEffectiveUntil(SALARY_TYPE_BASE, end)) {
            salaryByEmployee.computeIfAbsent(s.getEmployeeId(), k -> new ArrayList<>()).add(s);
        }

        Map<Long, BigDecimal> salaryByOrg = new TreeMap<>();
        Map<Long, BigDecimal> bonusByOrg = new TreeMap<>();
        Map<Long, BigDecimal> benefitByOrg = new TreeMap<>();
        int missingSalary = 0;
        int noOrg = 0;

        for (DimEmployee e : employees) {
            if (e.getOrgId() == null) {
                noOrg++;
                continue;
            }
            BigDecimal pay = monthlyPay(e, salaryByEmployee.get(e.getEmployeeId()), start, end, daysInMonth);
            if (pay.signum() == 0) missingSalary++;
            salaryByOrg.merge(e.getOrgId(), pay, BigDecimal::add);
        }

        for (FactBonus b : bonusRepository.findPaidBetween(start, end)) {
            DimEmployee e = employeeMap.get(b.getEmployeeId());
            if (e == null || e.getOrgId() == null || b.getAmount() == null) continue;
            bonusByOrg.merge(e.getOrgId(), b.getAmount(), BigDecimal::add);
        }
        for (FactBenefit b : benefitRepository.findUsedBetween(start, end)) {
            DimEmployee e = employeeMap.get(b.getEmployeeId());
            if (e == null || e.getOrgId() == null || b.getAmount() == null) continue;
            benefitByOrg.merge(e.getOrgId(), b.getAmount(), BigDecimal::add);
        }

        String key = ym.toString();
        actualRepository.deleteByYearMonthAndCostTypeIn(key, AUTO_COST_TYPES);
        actualRepository.flush();

        Rates rates = SocialInsuranceRates.of(ym.getYear());
        BigDecimal insuranceRate = totalInsuranceRate(rates);
        LocalDateTime now = LocalDateTime.now();

        Set<Long> orgIds = new TreeSet<>();
        orgIds.addAll(salaryByOrg.keySet());
        orgIds.addAll(bonusByOrg.keySet());
        orgIds.addAll(benefitByOrg.keySet());

        int rows = 0;
        BigDecimal total = BigDecimal.ZERO;
        for (Long orgId : orgIds) {
            BigDecimal salary = won(salaryByOrg.getOrDefault(orgId, BigDecimal.ZERO));
            BigDecimal bonus = won(bonusByOrg.getOrDefault(orgId, BigDecimal.ZERO));
            BigDecimal benefit = won(benefitByOrg.getOrDefault(orgId, BigDecimal.ZERO));
            BigDecimal insurance = won(salary.add(bonus).multiply(insuranceRate));

            rows += save(key, orgId, COST_SALARY, salary, now);
            rows += save(key, orgId, COST_BONUS, bonus, now);
            rows += save(key, orgId, COST_BENEFIT, benefit, now);
            rows += save(key, orgId, COST_INSURANCE, insurance, now);
            total = total.add(salary).add(bonus).add(benefit).add(insurance);
        }

        return LaborCostActualCalcResponse.builder()
                .yearMonth(key)
                .employeeCount(employees.size())
                .missingSalaryCount(missingSalary)
                .noOrgCount(noOrg)
                .orgCount(orgIds.size())
                .rowCount(rows)
                .totalAmount(total)
                .build();
    }

    public LaborCostFormulaResponse formula(Integer year) {
        int y = year != null ? year : LocalDate.now().getYear();
        Rates r = SocialInsuranceRates.of(y);
        List<LaborCostFormulaResponse.Item> items = List.of(
                new LaborCostFormulaResponse.Item("급여",
                        "연봉 ÷ 12 ÷ 해당 월 일수 × 재직일수",
                        "급여 이력(기본급)에서 그날 적용된 연봉으로 하루씩 계산해 합산합니다. 입사일·퇴사일 당일도 재직으로 봅니다."),
                new LaborCostFormulaResponse.Item("상여", "해당 월 지급일 상여 합계", "상여 지급일이 그 달에 속하는 금액의 합입니다."),
                new LaborCostFormulaResponse.Item("복지비", "해당 월 사용일 복지 합계", "복지 사용일이 그 달에 속하는 금액의 합입니다. 4대보험 대상에서는 제외합니다."),
                new LaborCostFormulaResponse.Item("국민연금", pct(r.pension()), "사업주 부담분 (급여+상여 기준)"),
                new LaborCostFormulaResponse.Item("건강보험", pct(r.health()), "사업주 부담분 (급여+상여 기준)"),
                new LaborCostFormulaResponse.Item("장기요양", pct(r.longTermCare()) + " (건강보험료 대비)", "건강보험료 × 장기요양 요율, 사업주 부담분"),
                new LaborCostFormulaResponse.Item("고용보험", pct(r.employment()), "실업급여 0.9% + 고용안정·직업능력개발 0.25% (150인 미만 기준)"),
                new LaborCostFormulaResponse.Item("산재보험", pct(r.accident()), "업종별 평균 요율 가정. 실제 업종 요율과 다를 수 있습니다."),
                new LaborCostFormulaResponse.Item("4대보험 합계",
                        pct(totalInsuranceRate(r)) + " (급여+상여 × 합계율)",
                        "국민연금 + 건강보험 × (1 + 장기요양) + 고용보험 + 산재보험. 기준소득월액 상한·하한은 반영하지 않았습니다.")
        );
        return LaborCostFormulaResponse.builder().year(y).items(items).build();
    }

    private BigDecimal monthlyPay(DimEmployee e, List<HistSalary> salaries, LocalDate start, LocalDate end, int daysInMonth) {
        if (salaries == null || salaries.isEmpty()) return BigDecimal.ZERO;
        LocalDate from = e.getJoinDate().isAfter(start) ? e.getJoinDate() : start;
        LocalDate to = (e.getResignDate() != null && e.getResignDate().isBefore(end)) ? e.getResignDate() : end;

        BigDecimal sum = BigDecimal.ZERO;
        int idx = -1;
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            while (idx + 1 < salaries.size() && !salaries.get(idx + 1).getEffectiveDate().isAfter(d)) idx++;
            if (idx < 0 || salaries.get(idx).getAnnualSalary() == null) continue;
            sum = sum.add(salaries.get(idx).getAnnualSalary()
                    .divide(BigDecimal.valueOf(12L * daysInMonth), 10, RoundingMode.HALF_UP));
        }
        return sum;
    }

    private int save(String yearMonth, Long orgId, String costType, BigDecimal amount, LocalDateTime now) {
        if (amount.signum() == 0) return 0;
        FactLaborCostActual row = new FactLaborCostActual();
        row.setYearMonth(yearMonth);
        row.setOrgId(orgId);
        row.setCostType(costType);
        row.setActualLaborCost(amount);
        row.setCreatedAt(now);
        row.setUpdatedAt(now);
        actualRepository.save(row);
        return 1;
    }

    private BigDecimal totalInsuranceRate(Rates r) {
        return r.pension()
                .add(r.health().multiply(BigDecimal.ONE.add(r.longTermCare())))
                .add(r.employment())
                .add(r.accident());
    }

    private BigDecimal won(BigDecimal v) {
        return v.setScale(0, RoundingMode.HALF_UP);
    }

    private String pct(BigDecimal rate) {
        return rate.multiply(BigDecimal.valueOf(100)).stripTrailingZeros().toPlainString() + "%";
    }

    private YearMonth parse(String text) {
        if (text == null || text.isBlank()) {
            throw BusinessRuleException.badRequest("계산할 연월(YYYY-MM)이 필요합니다.");
        }
        try {
            return YearMonth.parse(text.trim());
        } catch (DateTimeException ex) {
            throw BusinessRuleException.badRequest("연월 형식이 올바르지 않습니다. (예: 2026-05)");
        }
    }
}
