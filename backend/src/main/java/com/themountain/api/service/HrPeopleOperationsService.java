package com.themountain.api.service;

import com.themountain.api.service.support.ResponseNames;

import com.themountain.api.service.support.MasterCrudSupport;
import com.themountain.api.service.support.MasterReferences;
import com.themountain.api.service.support.TransactionReferences;

import com.themountain.api.dto.hr.FactBenefitRequest;
import com.themountain.api.dto.hr.FactBenefitResponse;
import com.themountain.api.dto.hr.FactBonusRequest;
import com.themountain.api.dto.hr.FactBonusResponse;
import com.themountain.api.dto.hr.FactLeaveRequest;
import com.themountain.api.dto.hr.FactLeaveResponse;
import com.themountain.api.dto.hr.FactOvertimeRequest;
import com.themountain.api.dto.hr.FactOvertimeResponse;
import com.themountain.api.dto.hr.FactPerformanceEvaluationRequest;
import com.themountain.api.dto.hr.FactPerformanceEvaluationResponse;
import com.themountain.api.dto.hr.FactRecruitmentRequest;
import com.themountain.api.dto.hr.FactRecruitmentResponse;
import com.themountain.api.dto.hr.FactTrainingRequest;
import com.themountain.api.dto.hr.FactTrainingResponse;
import com.themountain.api.dto.hr.LeaveBalanceResponse;
import com.themountain.api.entity.FactLeave;
import com.themountain.api.entity.FactRecruitment;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.DimEmployeeRepository;
import com.themountain.api.repository.FactBenefitRepository;
import com.themountain.api.repository.FactBonusRepository;
import com.themountain.api.repository.FactLeaveRepository;
import com.themountain.api.repository.FactOvertimeRepository;
import com.themountain.api.repository.FactPerformanceEvaluationRepository;
import com.themountain.api.repository.FactRecruitmentRepository;
import com.themountain.api.repository.FactTrainingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.time.LocalDate;

/**
 * HR 운영 데이터 조회·등록·상태 처리를 담당한다.
 * 기존 API 계약과 근태/인사 이력 업무 규칙을 유지한다.
 */

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HrPeopleOperationsService {
    private final LeaveBalanceService leaveBalanceService;
    private final FactLeaveRepository leaveRepository;
    private final FactBenefitRepository benefitRepository;
    private final FactBonusRepository bonusRepository;
    private final FactOvertimeRepository overtimeRepository;
    private final FactPerformanceEvaluationRepository evaluationRepository;
    private final FactRecruitmentRepository recruitmentRepository;
    private final DimEmployeeRepository employeeRepository;
    private final FactTrainingRepository trainingRepository;
    private final MasterReferences refs;
    private final TransactionReferences txRefs;

    public Page<FactLeaveResponse> listLeave(Pageable p) { return ResponseNames.fillPage(leaveRepository.findAll(p).map(FactLeaveResponse::from)); }

    public Optional<FactLeaveResponse> getLeave(Long id) { return ResponseNames.fillOptional(leaveRepository.findById(id).map(FactLeaveResponse::from)); }

    @Transactional
    public FactLeaveResponse createLeave(FactLeaveRequest r) {
        refs.employee(r.getEmployeeId());
        if (r.getEndDate().isBefore(r.getStartDate())) {
            throw BusinessRuleException.badRequest("종료일은 시작일보다 빠를 수 없습니다.");
        }
        if (leaveRepository.existsByEmployeeIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                r.getEmployeeId(), r.getEndDate(), r.getStartDate())) {
            throw BusinessRuleException.badRequest("같은 기간에 이미 등록된 휴가가 있습니다.");
        }
        validateAnnualLeaveLimit(r);
        return ResponseNames.fillOne(FactLeaveResponse.from(leaveRepository.save(r.toEntity())));
    }

    // 연차는 잔여 일수를 넘겨 등록할 수 없다. 같은 직원의 동시 등록은 직원 행 잠금으로 막는다.
    private void validateAnnualLeaveLimit(FactLeaveRequest r) {
        if (!LeaveBalanceService.LEAVE_TYPE_ANNUAL.equals(r.getLeaveType())) return;

        LeaveBalanceResponse balance = leaveBalanceService.getBalanceForUpdate(
                r.getEmployeeId(), r.getStartDate()
        );

        if (r.getDays().compareTo(balance.getRemainingDays()) > 0) {
            throw BusinessRuleException.badRequest(
                    "잔여 연차(" + balance.getRemainingDays().stripTrailingZeros().toPlainString()
                            + "일)를 초과해 등록할 수 없습니다. 요청: "
                            + r.getDays().stripTrailingZeros().toPlainString() + "일"
            );
        }
    }

    // 이미 시작된(사용한) 휴가를 지우면 연차 잔여가 되살아나므로 시작 전 휴가만 삭제할 수 있다.
    @Transactional
    public boolean deleteLeave(Long id) {
        FactLeave leave = leaveRepository.findById(id).orElse(null);
        if (leave != null && !leave.getStartDate().isAfter(LocalDate.now())) {
            throw BusinessRuleException.badRequest("이미 시작된 휴가는 삭제할 수 없습니다.");
        }
        return MasterCrudSupport.delete(leaveRepository, id);
    }

    public Page<FactBenefitResponse> listBenefits(Pageable p) { return ResponseNames.fillPage(benefitRepository.findAll(p).map(FactBenefitResponse::from)); }

    public Optional<FactBenefitResponse> getBenefit(Long id) { return ResponseNames.fillOptional(benefitRepository.findById(id).map(FactBenefitResponse::from)); }

    @Transactional public FactBenefitResponse createBenefit(FactBenefitRequest r) { refs.employee(r.getEmployeeId()); return ResponseNames.fillOne(FactBenefitResponse.from(benefitRepository.save(r.toEntity()))); }

    @Transactional public boolean deleteBenefit(Long id) { return MasterCrudSupport.delete(benefitRepository, id); }

    public Page<FactBonusResponse> listBonuses(Pageable p) { return ResponseNames.fillPage(bonusRepository.findAll(p).map(FactBonusResponse::from)); }

    public Optional<FactBonusResponse> getBonus(Long id) { return ResponseNames.fillOptional(bonusRepository.findById(id).map(FactBonusResponse::from)); }

    @Transactional public FactBonusResponse createBonus(FactBonusRequest r) { refs.employee(r.getEmployeeId()); return ResponseNames.fillOne(FactBonusResponse.from(bonusRepository.save(r.toEntity()))); }

    @Transactional public boolean deleteBonus(Long id) { return MasterCrudSupport.delete(bonusRepository, id); }

    public Page<FactOvertimeResponse> listOvertime(Pageable p) { return ResponseNames.fillPage(overtimeRepository.findAll(p).map(FactOvertimeResponse::from)); }

    public Optional<FactOvertimeResponse> getOvertime(Long id) { return ResponseNames.fillOptional(overtimeRepository.findById(id).map(FactOvertimeResponse::from)); }

    @Transactional public FactOvertimeResponse createOvertime(FactOvertimeRequest r) { refs.employee(r.getEmployeeId()); return ResponseNames.fillOne(FactOvertimeResponse.from(overtimeRepository.save(r.toEntity()))); }

    @Transactional public boolean deleteOvertime(Long id) { return MasterCrudSupport.delete(overtimeRepository, id); }

    public Page<FactPerformanceEvaluationResponse> listEvaluations(Pageable p) { return ResponseNames.fillPage(evaluationRepository.findAll(p).map(FactPerformanceEvaluationResponse::from)); }

    public Optional<FactPerformanceEvaluationResponse> getEvaluation(Long id) { return ResponseNames.fillOptional(evaluationRepository.findById(id).map(FactPerformanceEvaluationResponse::from)); }

    private static final List<String> EVALUATION_GRADES = List.of("S", "A", "B", "C", "D");

    @Transactional
    public FactPerformanceEvaluationResponse createEvaluation(FactPerformanceEvaluationRequest r) {
        refs.employee(r.getEmployeeId());
        refs.employee(r.getEvaluatorEmployeeId());
        if (!EVALUATION_GRADES.contains(r.getEvalGrade())) {
            throw BusinessRuleException.badRequest("등급은 S/A/B/C/D 중 하나여야 합니다.");
        }

        if (r.getEmployeeId().equals(r.getEvaluatorEmployeeId())) {
            throw BusinessRuleException.badRequest("본인을 평가할 수 없습니다. 다른 직원을 평가자로 선택해 주세요.");
        }

        return ResponseNames.fillOne(FactPerformanceEvaluationResponse.from(evaluationRepository.save(r.toEntity())));
    }

    @Transactional public boolean deleteEvaluation(Long id) { return MasterCrudSupport.delete(evaluationRepository, id); }

    public Page<FactRecruitmentResponse> listRecruitments(Pageable p) { return ResponseNames.fillPage(recruitmentRepository.findAll(p).map(FactRecruitmentResponse::from)); }

    public Optional<FactRecruitmentResponse> getRecruitment(Long id) { return ResponseNames.fillOptional(recruitmentRepository.findById(id).map(FactRecruitmentResponse::from)); }

    @Transactional public FactRecruitmentResponse createRecruitment(FactRecruitmentRequest r) {
        refs.employee(r.getEmployeeId());
        txRefs.recruitChannel(r.getRecruitChannelId());
        FactRecruitment entity = r.toEntity();
        // 입사일은 직원 마스터의 입사일로 서버가 채운다
        entity.setHireDate(employeeRepository.findById(r.getEmployeeId())
                .orElseThrow(() -> BusinessRuleException.badRequest("선택한 직원을 찾을 수 없습니다.")).getJoinDate());
        return ResponseNames.fillOne(FactRecruitmentResponse.from(recruitmentRepository.save(entity)));
    }

    @Transactional public boolean deleteRecruitment(Long id) { return MasterCrudSupport.delete(recruitmentRepository, id); }

    public Page<FactTrainingResponse> listTraining(Pageable p) { return ResponseNames.fillPage(trainingRepository.findAll(p).map(FactTrainingResponse::from)); }

    public Optional<FactTrainingResponse> getTraining(Long id) { return ResponseNames.fillOptional(trainingRepository.findById(id).map(FactTrainingResponse::from)); }

    @Transactional public FactTrainingResponse createTraining(FactTrainingRequest r) { refs.employee(r.getEmployeeId()); return ResponseNames.fillOne(FactTrainingResponse.from(trainingRepository.save(r.toEntity()))); }

    @Transactional public boolean deleteTraining(Long id) { return MasterCrudSupport.delete(trainingRepository, id); }
}
