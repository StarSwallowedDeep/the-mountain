package com.themountain.api.service;

import com.themountain.api.service.support.ResponseNames;

import com.themountain.api.service.support.MasterCrudSupport;
import com.themountain.api.service.support.MasterReferences;

import com.themountain.api.dto.hr.FactLaborCostActualResponse;
import com.themountain.api.dto.hr.FactLaborCostPlanRequest;
import com.themountain.api.dto.hr.FactLaborCostPlanResponse;
import com.themountain.api.dto.hr.HistSalaryIncreaseRateResponse;
import com.themountain.api.dto.hr.HistSalaryRequest;
import com.themountain.api.dto.hr.HistSalaryResponse;
import com.themountain.api.entity.HistSalary;
import com.themountain.api.repository.FactLaborCostActualRepository;
import com.themountain.api.repository.FactLaborCostPlanRepository;
import com.themountain.api.repository.HistSalaryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Optional;

/**
 * HR 운영 데이터 조회·등록·상태 처리를 담당한다.
 * 기존 API 계약과 근태/인사 이력 업무 규칙을 유지한다.
 */

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HrCompensationService {
    private final FactLaborCostActualRepository laborCostActualRepository;
    private final FactLaborCostPlanRepository laborCostPlanRepository;
    private final HistSalaryRepository salaryRepository;
    private final MasterReferences refs;

    public Page<FactLaborCostActualResponse> listLaborCostActuals(Pageable p) { return ResponseNames.fillPage(laborCostActualRepository.findAll(p).map(FactLaborCostActualResponse::from)); }

    public Optional<FactLaborCostActualResponse> getLaborCostActual(Long id) { return ResponseNames.fillOptional(laborCostActualRepository.findById(id).map(FactLaborCostActualResponse::from)); }

    public Page<FactLaborCostPlanResponse> listLaborCostPlans(Pageable p) { return ResponseNames.fillPage(laborCostPlanRepository.findAll(p).map(FactLaborCostPlanResponse::from)); }

    public Optional<FactLaborCostPlanResponse> getLaborCostPlan(Long id) { return ResponseNames.fillOptional(laborCostPlanRepository.findById(id).map(FactLaborCostPlanResponse::from)); }

    @Transactional public FactLaborCostPlanResponse createLaborCostPlan(FactLaborCostPlanRequest r) { refs.organization(r.getOrgId()); return ResponseNames.fillOne(FactLaborCostPlanResponse.from(laborCostPlanRepository.save(r.toEntity()))); }

    @Transactional public boolean deleteLaborCostPlan(Long id) { return MasterCrudSupport.delete(laborCostPlanRepository, id); }

    public Page<HistSalaryResponse> listSalaryHistory(Pageable p) { return ResponseNames.fillPage(salaryRepository.findAll(p).map(HistSalaryResponse::from)); }

    public Optional<HistSalaryResponse> getSalaryHistory(Long id) { return ResponseNames.fillOptional(salaryRepository.findById(id).map(HistSalaryResponse::from)); }

    public HistSalaryIncreaseRateResponse calcIncreaseRate(String employeeId, String salaryType, LocalDate effectiveDate, BigDecimal annualSalary) {
        Optional<HistSalary> previous = salaryRepository
                .findFirstByEmployeeIdAndSalaryTypeAndEffectiveDateLessThanOrderByEffectiveDateDescSalaryIdDesc(employeeId, salaryType, effectiveDate);
        if (previous.isEmpty() || previous.get().getAnnualSalary().signum() == 0) {
            return new HistSalaryIncreaseRateResponse(previous.map(HistSalary::getAnnualSalary).orElse(null), null);
        }
        BigDecimal prev = previous.get().getAnnualSalary();
        // 인상률(%) = (이번 급여 - 이전 급여) ÷ 이전 급여 × 100
        BigDecimal rate = annualSalary.subtract(prev).multiply(BigDecimal.valueOf(100)).divide(prev, 2, RoundingMode.HALF_UP);
        return new HistSalaryIncreaseRateResponse(prev, rate);
    }

    @Transactional public HistSalaryResponse createSalaryHistory(HistSalaryRequest r) { refs.employee(r.getEmployeeId()); return ResponseNames.fillOne(HistSalaryResponse.from(salaryRepository.save(r.toEntity()))); }

    @Transactional public boolean deleteSalaryHistory(Long id) { return MasterCrudSupport.delete(salaryRepository, id); }
}