package com.themountain.api.service;

import com.themountain.api.dto.admin.EmploymentHistoryResponse;
import com.themountain.api.dto.hr.DimEmployeeResponse;
import com.themountain.api.dto.hr.DimJobResponse;
import com.themountain.api.dto.hr.DimOrganizationResponse;
import com.themountain.api.dto.hr.DimPositionResponse;
import com.themountain.api.dto.hr.DimRecruitChannelResponse;
import com.themountain.api.dto.hr.DimTerminationReasonResponse;
import com.themountain.api.dto.hr.FactAttendanceRequest;
import com.themountain.api.dto.hr.FactAttendanceResponse;
import com.themountain.api.dto.hr.FactBenefitRequest;
import com.themountain.api.dto.hr.FactBenefitResponse;
import com.themountain.api.dto.hr.FactBonusRequest;
import com.themountain.api.dto.hr.FactBonusResponse;
import com.themountain.api.dto.hr.FactLaborCostActualResponse;
import com.themountain.api.dto.hr.FactLaborCostPlanRequest;
import com.themountain.api.dto.hr.FactLaborCostPlanResponse;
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
import com.themountain.api.dto.hr.HistEmploymentResponse;
import com.themountain.api.dto.hr.HistSalaryIncreaseRateResponse;
import com.themountain.api.dto.hr.HistSalaryRequest;
import com.themountain.api.dto.hr.HistSalaryResponse;
import com.themountain.api.dto.hr.SnapHeadcountResponse;
import lombok.RequiredArgsConstructor;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HrDataService {
    private final HrMasterDataService masterDataService;
    private final HrAttendanceService attendanceService;
    private final HrPeopleOperationsService peopleOperationsService;
    private final HrCompensationService compensationService;
    private final HrHeadcountSnapshotService headcountSnapshotService;
    private final HrEmploymentHistoryQueryService employmentHistoryQueryService;

    public Page<DimEmployeeResponse> listEmployees(Pageable pageable) {
        return masterDataService.listEmployees(pageable);
    }

    public Optional<DimEmployeeResponse> getEmployee(String id) {
        return masterDataService.getEmployee(id);
    }

    public Page<DimJobResponse> listJobs(Pageable pageable) {
        return masterDataService.listJobs(pageable);
    }

    public Optional<DimJobResponse> getJob(Long id) {
        return masterDataService.getJob(id);
    }

    public Page<DimOrganizationResponse> listOrganizations(Pageable pageable) {
        return masterDataService.listOrganizations(pageable);
    }

    public Optional<DimOrganizationResponse> getOrganization(Long id) {
        return masterDataService.getOrganization(id);
    }

    public Page<DimPositionResponse> listPositions(Pageable pageable) {
        return masterDataService.listPositions(pageable);
    }

    public Optional<DimPositionResponse> getPosition(Long id) {
        return masterDataService.getPosition(id);
    }

    public Page<DimRecruitChannelResponse> listRecruitChannels(Pageable pageable) {
        return masterDataService.listRecruitChannels(pageable);
    }

    public Optional<DimRecruitChannelResponse> getRecruitChannel(String id) {
        return masterDataService.getRecruitChannel(id);
    }

    public Page<DimTerminationReasonResponse> listTerminationReasons(Pageable pageable) {
        return masterDataService.listTerminationReasons(pageable);
    }

    public Optional<DimTerminationReasonResponse> getTerminationReason(String id) {
        return masterDataService.getTerminationReason(id);
    }

    public Page<FactAttendanceResponse> listAttendance(String employeeId, Pageable pageable) {
        return attendanceService.listAttendance(employeeId, pageable);
    }

    public Optional<FactAttendanceResponse> getAttendance(Long id) {
        return attendanceService.getAttendance(id);
    }

    @Transactional
    public FactAttendanceResponse createAttendance(FactAttendanceRequest request) {
        return attendanceService.createAttendance(request);
    }

    @Transactional
    public Optional<FactAttendanceResponse> updateAttendance(Long id, FactAttendanceRequest request) {
        return attendanceService.updateAttendance(id, request);
    }

    @Transactional
    public boolean deleteAttendance(Long id) {
        return attendanceService.deleteAttendance(id);
    }

    @Transactional
    public FactAttendanceResponse checkIn(String employeeId) {
        return attendanceService.checkIn(employeeId);
    }

    @Transactional
    public FactAttendanceResponse checkOut(String employeeId) {
        return attendanceService.checkOut(employeeId);
    }

    public Page<FactLeaveResponse> listLeave(Pageable p) {
        return peopleOperationsService.listLeave(p);
    }

    public Optional<FactLeaveResponse> getLeave(Long id) {
        return peopleOperationsService.getLeave(id);
    }

    @Transactional
    public FactLeaveResponse createLeave(FactLeaveRequest r) {
        return peopleOperationsService.createLeave(r);
    }

    @Transactional
    public boolean deleteLeave(Long id) {
        return peopleOperationsService.deleteLeave(id);
    }

    public Page<FactBenefitResponse> listBenefits(Pageable p) {
        return peopleOperationsService.listBenefits(p);
    }

    public Optional<FactBenefitResponse> getBenefit(Long id) {
        return peopleOperationsService.getBenefit(id);
    }

    @Transactional
    public FactBenefitResponse createBenefit(FactBenefitRequest r) {
        return peopleOperationsService.createBenefit(r);
    }

    @Transactional
    public boolean deleteBenefit(Long id) {
        return peopleOperationsService.deleteBenefit(id);
    }

    public Page<FactBonusResponse> listBonuses(Pageable p) {
        return peopleOperationsService.listBonuses(p);
    }

    public Optional<FactBonusResponse> getBonus(Long id) {
        return peopleOperationsService.getBonus(id);
    }

    @Transactional
    public FactBonusResponse createBonus(FactBonusRequest r) {
        return peopleOperationsService.createBonus(r);
    }

    @Transactional
    public boolean deleteBonus(Long id) {
        return peopleOperationsService.deleteBonus(id);
    }

    public Page<FactLaborCostActualResponse> listLaborCostActuals(Pageable p) {
        return compensationService.listLaborCostActuals(p);
    }

    public Optional<FactLaborCostActualResponse> getLaborCostActual(Long id) {
        return compensationService.getLaborCostActual(id);
    }

    public Page<FactLaborCostPlanResponse> listLaborCostPlans(Pageable p) {
        return compensationService.listLaborCostPlans(p);
    }

    public Optional<FactLaborCostPlanResponse> getLaborCostPlan(Long id) {
        return compensationService.getLaborCostPlan(id);
    }

    @Transactional
    public FactLaborCostPlanResponse createLaborCostPlan(FactLaborCostPlanRequest r) {
        return compensationService.createLaborCostPlan(r);
    }

    @Transactional
    public boolean deleteLaborCostPlan(Long id) {
        return compensationService.deleteLaborCostPlan(id);
    }

    public Page<FactOvertimeResponse> listOvertime(Pageable p) {
        return peopleOperationsService.listOvertime(p);
    }

    public Optional<FactOvertimeResponse> getOvertime(Long id) {
        return peopleOperationsService.getOvertime(id);
    }

    @Transactional
    public FactOvertimeResponse createOvertime(FactOvertimeRequest r) {
        return peopleOperationsService.createOvertime(r);
    }

    @Transactional
    public boolean deleteOvertime(Long id) {
        return peopleOperationsService.deleteOvertime(id);
    }

    public Page<FactPerformanceEvaluationResponse> listEvaluations(Pageable p) {
        return peopleOperationsService.listEvaluations(p);
    }

    public Optional<FactPerformanceEvaluationResponse> getEvaluation(Long id) {
        return peopleOperationsService.getEvaluation(id);
    }

    @Transactional
    public FactPerformanceEvaluationResponse createEvaluation(FactPerformanceEvaluationRequest r) {
        return peopleOperationsService.createEvaluation(r);
    }

    @Transactional
    public boolean deleteEvaluation(Long id) {
        return peopleOperationsService.deleteEvaluation(id);
    }

    public Page<FactRecruitmentResponse> listRecruitments(Pageable p) {
        return peopleOperationsService.listRecruitments(p);
    }

    public Optional<FactRecruitmentResponse> getRecruitment(Long id) {
        return peopleOperationsService.getRecruitment(id);
    }

    @Transactional
    public FactRecruitmentResponse createRecruitment(FactRecruitmentRequest r) {
        return peopleOperationsService.createRecruitment(r);
    }

    @Transactional
    public boolean deleteRecruitment(Long id) {
        return peopleOperationsService.deleteRecruitment(id);
    }

    public Page<FactTrainingResponse> listTraining(Pageable p) {
        return peopleOperationsService.listTraining(p);
    }

    public Optional<FactTrainingResponse> getTraining(Long id) {
        return peopleOperationsService.getTraining(id);
    }

    @Transactional
    public FactTrainingResponse createTraining(FactTrainingRequest r) {
        return peopleOperationsService.createTraining(r);
    }

    @Transactional
    public boolean deleteTraining(Long id) {
        return peopleOperationsService.deleteTraining(id);
    }

    public Page<HistSalaryResponse> listSalaryHistory(Pageable p) {
        return compensationService.listSalaryHistory(p);
    }

    public Optional<HistSalaryResponse> getSalaryHistory(Long id) {
        return compensationService.getSalaryHistory(id);
    }

    public HistSalaryIncreaseRateResponse calcSalaryIncreaseRate(String employeeId, String salaryType, LocalDate effectiveDate, BigDecimal annualSalary) {
        return compensationService.calcIncreaseRate(employeeId, salaryType, effectiveDate, annualSalary);
    }

    @Transactional
    public HistSalaryResponse createSalaryHistory(HistSalaryRequest r) {
        return compensationService.createSalaryHistory(r);
    }

    @Transactional
    public boolean deleteSalaryHistory(Long id) {
        return compensationService.deleteSalaryHistory(id);
    }

    public Page<SnapHeadcountResponse> listHeadcountSnapshots(Pageable p) {
        return headcountSnapshotService.listHeadcountSnapshots(p);
    }

    public Optional<SnapHeadcountResponse> getHeadcountSnapshot(Long id) {
        return headcountSnapshotService.getHeadcountSnapshot(id);
    }

    public Page<EmploymentHistoryResponse> listEmploymentHistory(Pageable pageable) {
        return employmentHistoryQueryService.listEmploymentHistory(pageable);
    }

    public Optional<HistEmploymentResponse> getEmploymentHistory(Long id) {
        return employmentHistoryQueryService.getEmploymentHistory(id);
    }
}
