package com.themountain.api.service;

import com.themountain.api.dto.hr.LeaveBalanceResponse;
import com.themountain.api.entity.DimEmployee;
import com.themountain.api.entity.DimLeavePolicy;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.DimEmployeeRepository;
import com.themountain.api.repository.DimLeavePolicyRepository;
import com.themountain.api.repository.FactLeaveRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * 입사일 기준 연차 기간의 부여·사용·잔여 일수를 계산한다.
 * 연차는 입사 기념일마다 새 기간이 시작되므로 별도 초기화 작업이 필요 없다.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LeaveBalanceService {

    public static final String LEAVE_TYPE_ANNUAL = "연차";

    private final DimEmployeeRepository employeeRepo;
    private final DimLeavePolicyRepository leavePolicyRepo;
    private final FactLeaveRepository leaveRepo;

    public LeaveBalanceResponse getBalance(String employeeId, LocalDate asOfDate) {
        DimEmployee employee = employeeRepo.findById(employeeId)
                .orElseThrow(() -> BusinessRuleException.notFound("직원 정보를 찾을 수 없습니다: " + employeeId));

        return calculate(employee, asOfDate);
    }

    /** 연차 등록 직전 한도 검증용. 같은 직원의 동시 등록을 막기 위해 직원 행을 잠근 뒤 계산한다. */
    @Transactional
    public LeaveBalanceResponse getBalanceForUpdate(String employeeId, LocalDate asOfDate) {
        DimEmployee employee = employeeRepo.findByEmployeeIdForUpdate(employeeId)
                .orElseThrow(() -> BusinessRuleException.notFound("직원 정보를 찾을 수 없습니다: " + employeeId));

        return calculate(employee, asOfDate);
    }

    private LeaveBalanceResponse calculate(DimEmployee employee, LocalDate asOfDate) {
        LocalDate joinDate = employee.getJoinDate();

        if (joinDate == null) {
            throw BusinessRuleException.badRequest("입사일이 없어 연차를 계산할 수 없습니다.");
        }

        if (asOfDate.isBefore(joinDate)) {
            throw BusinessRuleException.badRequest("입사일 이전 날짜의 연차는 계산할 수 없습니다.");
        }

        int completedYears = (int) ChronoUnit.YEARS.between(joinDate, asOfDate);
        LocalDate periodStart = joinDate.plusYears(completedYears);
        LocalDate periodEnd = joinDate.plusYears(completedYears + 1L).minusDays(1);

        BigDecimal granted = calculateGrantedDays(completedYears, periodStart, asOfDate);

        BigDecimal used = leaveRepo.sumDaysInPeriod(
                employee.getEmployeeId(), LEAVE_TYPE_ANNUAL, periodStart, periodEnd
        );

        return LeaveBalanceResponse.builder()
                .employeeId(employee.getEmployeeId())
                .asOfDate(asOfDate)
                .tenureYear(completedYears + 1)
                .periodStart(periodStart)
                .periodEnd(periodEnd)
                .grantedDays(granted)
                .usedDays(used)
                .remainingDays(granted.subtract(used))
                .build();
    }

    private BigDecimal calculateGrantedDays(int completedYears, LocalDate periodStart, LocalDate asOfDate) {
        List<DimLeavePolicy> policies = leavePolicyRepo.findAllByOrderByMinYearsAsc();

        DimLeavePolicy matched = policies.stream()
                .filter(policy -> completedYears >= policy.getMinYears()
                        && (policy.getMaxYears() == null || completedYears < policy.getMaxYears()))
                .findFirst()
                .orElseThrow(() -> BusinessRuleException.badRequest(
                        "근속 " + completedYears + "년에 해당하는 연차 부여 기준이 없습니다."
                ));

        if (DimLeavePolicy.ACCRUAL_MONTHLY.equals(matched.getAccrualType())) {
            long elapsedMonths = ChronoUnit.MONTHS.between(periodStart, asOfDate);
            BigDecimal accrued = BigDecimal.valueOf(elapsedMonths);
            return accrued.min(matched.getGrantDays());
        }

        return matched.getGrantDays();
    }
}