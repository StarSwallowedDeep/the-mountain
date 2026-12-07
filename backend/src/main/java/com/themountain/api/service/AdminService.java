package com.themountain.api.service;

import com.themountain.api.service.support.ResponseNames;

import com.themountain.api.auth.AccountRole;
import com.themountain.api.auth.JwtUtil;

import com.themountain.api.dto.admin.CreateEmployeeRequest;
import com.themountain.api.dto.admin.CreateEmployeeResponse;
import com.themountain.api.dto.admin.UpdateEmployeeRequest;
import com.themountain.api.dto.admin.TerminateEmployeeRequest;
import com.themountain.api.dto.admin.EmployeeDetailResponse;
import com.themountain.api.dto.hr.DimJobResponse;
import com.themountain.api.dto.hr.DimPositionResponse;
import com.themountain.api.dto.hr.FactAttendanceResponse;
import com.themountain.api.dto.hr.FactBenefitResponse;
import com.themountain.api.dto.hr.FactBonusResponse;
import com.themountain.api.dto.hr.FactLeaveResponse;
import com.themountain.api.dto.hr.FactPerformanceEvaluationResponse;
import com.themountain.api.dto.hr.FactOvertimeResponse;
import com.themountain.api.dto.hr.FactRecruitmentResponse;
import com.themountain.api.dto.hr.FactTrainingResponse;
import com.themountain.api.dto.store.FactStoreEmployeeScheduleResponse;
import com.themountain.api.service.support.MasterNames;

import com.themountain.api.entity.DimEmployee;
import com.themountain.api.entity.DimJob;
import com.themountain.api.entity.SysLoginAccount;
import com.themountain.api.entity.HistEmployment;
import com.themountain.api.entity.HistEmployeeProfile;
import com.themountain.api.exception.BusinessRuleException;

import com.themountain.api.repository.DimEmployeeRepository;
import com.themountain.api.repository.DimJobRepository;
import com.themountain.api.repository.DimOrganizationRepository;
import com.themountain.api.repository.DimPositionRepository;
import com.themountain.api.repository.DimTerminationReasonRepository;
import com.themountain.api.repository.SysLoginAccountRepository;
import com.themountain.api.repository.HistEmploymentRepository;
import com.themountain.api.repository.HistEmployeeProfileRepository;
import com.themountain.api.repository.FactAttendanceRepository;
import com.themountain.api.repository.FactBenefitRepository;
import com.themountain.api.repository.FactBonusRepository;
import com.themountain.api.repository.FactLeaveRepository;
import com.themountain.api.repository.FactPerformanceEvaluationRepository;
import com.themountain.api.repository.FactOvertimeRepository;
import com.themountain.api.repository.FactTrainingRepository;
import com.themountain.api.repository.FactRecruitmentRepository;
import com.themountain.api.repository.FactStoreEmployeeScheduleRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.HashMap;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminService {

    private final DimEmployeeRepository employeeRepo;
    private final SysLoginAccountRepository loginAccountRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    private final DimOrganizationRepository organizationRepo;
    private final DimPositionRepository positionRepo;
    private final DimJobRepository jobRepo;
    private final DimTerminationReasonRepository terminationReasonRepo;

    private final HistEmploymentRepository employmentHistoryRepo;
    private final HistEmployeeProfileRepository profileHistoryRepo;
    private final FactAttendanceRepository attendanceRepo;
    private final FactLeaveRepository leaveRepo;
    private final FactOvertimeRepository overtimeRepo;
    private final FactTrainingRepository trainingRepo;
    private final FactBenefitRepository benefitRepo;
    private final FactBonusRepository bonusRepo;
    private final FactPerformanceEvaluationRepository evaluationRepo;
    private final FactRecruitmentRepository recruitmentRepo;
    private final FactStoreEmployeeScheduleRepository storeScheduleRepo;

    private final JdbcTemplate jdbcTemplate;
    private final StringIdGeneratorService idGenerator;
    private final MasterNames masterNames;

    // =====================================================
    // 1. 직원 등록
    // =====================================================

    @Transactional
    public CreateEmployeeResponse createEmployee(
            String token,
            CreateEmployeeRequest req
    ) {
        validateSuperAdmin(token);

        if (loginAccountRepo.existsByEmail(req.getEmail())) {
            throw BusinessRuleException.badRequest(
                    "이미 사용 중인 이메일입니다."
            );
        }

        String empId = idGenerator.prefixedUuid("EMP");

        DimEmployee emp = new DimEmployee();

        emp.setEmployeeId(empId);
        emp.setName(req.getName());
        emp.setBirthDate(req.getBirthDate());
        emp.setGender(req.getGender());
        emp.setJoinDate(LocalDate.now());

        Long positionId = req.getPositionId();

        if (positionId == null) {
            throw BusinessRuleException.badRequest(
                    "직급은 필수로 선택해야 합니다."
            );
        }

        if (!positionRepo.existsById(positionId)) {
            throw BusinessRuleException.badRequest(
                    "선택한 직급을 찾을 수 없습니다: " + positionId
            );
        }

        emp.setPositionId(positionId);

        Long jobId = req.getJobId();

        // 직무 ID가 전달되지 않으면 기존 기본 직무(HR)를 사용
        if (jobId == null) {
            jobId = jobRepo.findFirstByJobName("HR")
                    .map(DimJob::getJobId)
                    .orElseThrow(() ->
                            BusinessRuleException.badRequest(
                                    "기본 직무(HR)를 찾을 수 없습니다."
                            )
                    );
        }

        if (!jobRepo.existsById(jobId)) {
            throw BusinessRuleException.badRequest(
                    "선택한 직무를 찾을 수 없습니다: " + jobId
            );
        }

        emp.setJobId(jobId);

        Long orgId = req.getOrgId();

        // 조직 ID가 전달되지 않으면 기본 조직(경영지원본부)을 사용
        if (orgId == null) {
            orgId = organizationRepo.findFirstByOrgName("경영지원본부")
                    .map(org -> org.getOrgId())
                    .orElseThrow(() ->
                            BusinessRuleException.badRequest(
                                    "기본 조직(경영지원본부)을 찾을 수 없습니다."
                            )
                    );
        }

        if (!organizationRepo.existsById(orgId)) {
            throw BusinessRuleException.badRequest(
                    "선택한 조직을 찾을 수 없습니다: " + orgId
            );
        }

        emp.setOrgId(orgId);

        emp.setEmploymentType("정규");
        emp.setCheckInStandard(req.getCheckInStandard());
        emp.setCreatedAt(LocalDateTime.now());
        emp.setUpdatedAt(LocalDateTime.now());

        employeeRepo.save(emp);

        SysLoginAccount account = new SysLoginAccount();

        account.setAccountId(idGenerator.prefixedUuid("ACC"));

        account.setAccountType("직원");
        account.setRefId(empId);
        account.setEmail(req.getEmail());

        account.setPasswordHash(
                passwordEncoder.encode(req.getPassword())
        );

        account.setStatus("활성");

        account.setRole(
                req.getRole() != null
                        ? req.getRole()
                        : AccountRole.STAFF
        );

        account.setCreatedAt(LocalDateTime.now());
        account.setUpdatedAt(LocalDateTime.now());

        loginAccountRepo.save(account);

        // 신규 직원 입사 이력 자동 기록
        LocalDateTime historyNow = LocalDateTime.now();

        HistEmployment history = new HistEmployment();

        history.setEmployeeId(empId);
        history.setEventType("입사");
        history.setEventDate(emp.getJoinDate());
        history.setToOrgId(emp.getOrgId());
        history.setToPositionId(emp.getPositionId());
        history.setToJobId(emp.getJobId());
        history.setCreatedAt(historyNow);
        history.setUpdatedAt(historyNow);

        employmentHistoryRepo.save(history);

        return CreateEmployeeResponse.builder()
                .message("직원 계정이 생성되었습니다.")
                .employeeId(empId)
                .email(req.getEmail())
                .build();
    }

    // =====================================================
    // 2. 직원 목록 조회
    // =====================================================

    /** 어드민 직원 목록 페이지 조회. 직원 기준으로 페이지를 나누고 로그인 계정 정보를 붙인다. */
    @Transactional(readOnly = true)
    public org.springframework.data.domain.Page<Map<String, Object>> listEmployeePage(
            String token, org.springframework.data.domain.Pageable pageable) {

        validateEmployee(token);

        org.springframework.data.domain.Page<DimEmployee> page = employeeRepo.findAll(pageable);
        Map<String, SysLoginAccount> accounts = new HashMap<>();
        loginAccountRepo.findByAccountTypeAndRefIdIn("직원",
                page.getContent().stream().map(DimEmployee::getEmployeeId).toList())
                .forEach(account -> accounts.putIfAbsent(account.getRefId(), account));

        return page.map(employee -> {
            SysLoginAccount account = accounts.get(employee.getEmployeeId());
            if (account == null) {
                account = new SysLoginAccount();
                account.setRefId(employee.getEmployeeId());
            }
            return employeeAccountResponse(employee, account);
        });
    }

    // =====================================================
    // 3. 직원 정보 수정
    // =====================================================

    @Transactional
    public Map<String, Object> updateEmployee(
            String token,
            String employeeId,
            UpdateEmployeeRequest req
    ) {

        SysLoginAccount caller = validateSuperAdmin(token);

        DimEmployee employee = employeeRepo.findById(employeeId)
                .orElseThrow(() ->
                        BusinessRuleException.badRequest(
                                "직원 정보를 찾을 수 없습니다."
                        )
                );

        SysLoginAccount account = getEmployeeAccount(employeeId);

        if (employee.getResignDate() != null
                || !"활성".equals(account.getStatus())) {

            throw BusinessRuleException.badRequest(
                    "퇴사 또는 비활성 직원은 수정할 수 없습니다."
            );
        }

        if (req.getName() == null || req.getName().isBlank()
                || req.getEmail() == null || req.getEmail().isBlank()
                || req.getOrgId() == null
                || req.getPositionId() == null
                || req.getJobId() == null) {

            throw BusinessRuleException.badRequest(
                    "직원 이름, 이메일, 조직, 직급, 직무는 필수입니다."
            );
        }

        validateRole(req.getRole());

        String email = req.getEmail().trim();

        loginAccountRepo.findByEmail(email).ifPresent(existing -> {
            if (!existing.getAccountId().equals(account.getAccountId())) {
                throw BusinessRuleException.badRequest(
                        "이미 사용 중인 이메일입니다."
                );
            }
        });

        if (!organizationRepo.existsById(req.getOrgId())
                || !positionRepo.existsById(req.getPositionId())
                || !jobRepo.existsById(req.getJobId())) {

            throw BusinessRuleException.badRequest(
                    "선택한 조직, 직급 또는 직무를 찾을 수 없습니다."
            );
        }

        // 마지막 슈퍼관리자 권한 변경 방지
        if (AccountRole.SUPER_ADMIN.equals(account.getRole())
                && !AccountRole.SUPER_ADMIN.equals(req.getRole())) {

            ensureAdminCanBeDeactivated(account);
        }

        // 변경 전 조직·직급·직무 보관
        Long previousOrgId = employee.getOrgId();
        Long previousPositionId = employee.getPositionId();
        Long previousJobId = employee.getJobId();

        // 변경 전 기본정보 보관
        String previousName = employee.getName();
        LocalDate previousBirthDate = employee.getBirthDate();
        String previousGender = employee.getGender();
        String previousEmail = account.getEmail();
        String previousRole = account.getRole();
        LocalTime previousCheckInStandard = employee.getCheckInStandard();

        employee.setName(req.getName().trim());

        if (req.getBirthDate() != null) {
            employee.setBirthDate(req.getBirthDate());
        }

        if (req.getGender() != null && !req.getGender().isBlank()) {
            employee.setGender(req.getGender());
        }

        employee.setOrgId(req.getOrgId());
        employee.setPositionId(req.getPositionId());
        employee.setJobId(req.getJobId());
        employee.setCheckInStandard(req.getCheckInStandard());
        employee.setUpdatedAt(LocalDateTime.now());

        account.setEmail(email);
        account.setRole(req.getRole());
        account.setUpdatedAt(LocalDateTime.now());

        employeeRepo.save(employee);
        loginAccountRepo.save(account);

        // 조직·직급·직무 변경 여부 확인
        boolean orgChanged =
                !Objects.equals(previousOrgId, employee.getOrgId());

        boolean positionChanged =
                !Objects.equals(previousPositionId, employee.getPositionId());

        boolean jobChanged =
                !Objects.equals(previousJobId, employee.getJobId());

        // 실제 변경이 발생한 경우에만 인사 이력 기록
        if (orgChanged || positionChanged || jobChanged) {

            LocalDateTime historyNow = LocalDateTime.now();

            HistEmployment history = new HistEmployment();

            history.setEmployeeId(employeeId);

            // 조직 변경이 포함되면 이동, 직급 변경이 포함되면 승진, 직무만 바뀔 경우 직무변경
            history.setEventType(
                    orgChanged ? "이동" : positionChanged ? "승진" : "직무변경"
            );

            history.setEventDate(historyNow.toLocalDate());

            history.setFromOrgId(previousOrgId);
            history.setToOrgId(employee.getOrgId());

            history.setFromPositionId(previousPositionId);
            history.setToPositionId(employee.getPositionId());

            history.setFromJobId(previousJobId);
            history.setToJobId(employee.getJobId());

            history.setCreatedAt(historyNow);
            history.setUpdatedAt(historyNow);

            employmentHistoryRepo.save(history);
        }

        // 직원 기본정보 변경 이력 기록
        String changedBy = caller.getRefId();

        recordProfileChange(employeeId, "name", previousName, employee.getName(), changedBy);
        recordProfileChange(employeeId, "birthDate", previousBirthDate, employee.getBirthDate(), changedBy);
        recordProfileChange(employeeId, "gender", previousGender, employee.getGender(), changedBy);
        recordProfileChange(employeeId, "email", previousEmail, account.getEmail(), changedBy);
        recordProfileChange(employeeId, "role", previousRole, account.getRole(), changedBy);
        recordProfileChange(employeeId, "checkInStandard", previousCheckInStandard, employee.getCheckInStandard(), changedBy);

        return employeeAccountResponse(employee, account);
    }

    // 직원 기본정보 항목 하나의 변경 이력을 저장 (값이 같으면 기록하지 않음)
    private void recordProfileChange(
            String employeeId,
            String fieldName,
            Object oldValue,
            Object newValue,
            String changedBy
    ) {

        String oldText = oldValue != null ? oldValue.toString() : null;
        String newText = newValue != null ? newValue.toString() : null;

        if (Objects.equals(oldText, newText)) {
            return;
        }

        HistEmployeeProfile history = new HistEmployeeProfile();

        history.setEmployeeId(employeeId);
        history.setFieldName(fieldName);
        history.setOldValue(oldText);
        history.setNewValue(newText);
        history.setChangedBy(changedBy);

        profileHistoryRepo.save(history);
    }

    // =====================================================
    // 4. 직원 퇴사 처리
    // =====================================================

    @Transactional
    public Map<String, Object> terminateEmployee(
            String token,
            String employeeId,
            TerminateEmployeeRequest req
    ) {

        validateSuperAdmin(token);

        DimEmployee employee = employeeRepo.findById(employeeId)
                .orElseThrow(() ->
                        BusinessRuleException.badRequest(
                                "직원 정보를 찾을 수 없습니다."
                        )
                );

        SysLoginAccount account = getEmployeeAccount(employeeId);

        String callerAccountId =
                jwtUtil.getAccountIdFromToken(token);

        if (account.getAccountId().equals(callerAccountId)) {
            throw BusinessRuleException.badRequest(
                    "현재 로그인한 관리자 계정은 퇴사 처리할 수 없습니다."
            );
        }

        if (employee.getResignDate() != null
                || !"활성".equals(account.getStatus())) {

            throw BusinessRuleException.badRequest(
                    "이미 퇴사 또는 비활성 처리된 직원입니다."
            );
        }

        if (req.getResignDate() == null) {
            throw BusinessRuleException.badRequest(
                    "퇴사일은 필수입니다."
            );
        }

        if (req.getResignDate().isBefore(employee.getJoinDate())) {
            throw BusinessRuleException.badRequest(
                    "퇴사일은 입사일보다 빠를 수 없습니다."
            );
        }

        ensureAdminCanBeDeactivated(account);

        String reasonCode = req.getReasonCode();

        if (reasonCode != null && reasonCode.isBlank()) {
            reasonCode = null;
        }

        if (reasonCode != null
                && !terminationReasonRepo.existsById(reasonCode)) {

            throw BusinessRuleException.badRequest(
                    "등록되지 않은 퇴직 사유입니다."
            );
        }

        LocalDateTime now = LocalDateTime.now();

        // 직원 퇴사일 기록
        employee.setResignDate(req.getResignDate());
        employee.setUpdatedAt(now);

        // 로그인 계정 탈퇴 처리
        account.setStatus("탈퇴");
        account.setUpdatedAt(now);

        // 인사 퇴직 이력 기록
        HistEmployment history = new HistEmployment();

        history.setEmployeeId(employeeId);
        history.setEventType("퇴직");
        history.setEventDate(req.getResignDate());
        history.setFromOrgId(employee.getOrgId());
        history.setFromPositionId(employee.getPositionId());
        history.setFromJobId(employee.getJobId());
        history.setTerminationReasonCode(reasonCode);
        history.setCreatedAt(now);
        history.setUpdatedAt(now);

        employeeRepo.save(employee);
        loginAccountRepo.save(account);
        employmentHistoryRepo.save(history);

        return employeeAccountResponse(employee, account);
    }

    // =====================================================
    // 5. 직원 완전 삭제
    // =====================================================

    @Transactional
    public void deleteEmployee(
            String token,
            String employeeId
    ) {

        validateSuperAdmin(token);

        DimEmployee employee = employeeRepo.findById(employeeId)
                .orElseThrow(() ->
                        BusinessRuleException.badRequest(
                                "직원 정보를 찾을 수 없습니다."
                        )
                );

        SysLoginAccount account = getEmployeeAccount(employeeId);

        String callerAccountId =
                jwtUtil.getAccountIdFromToken(token);

        if (account.getAccountId().equals(callerAccountId)) {
            throw BusinessRuleException.badRequest(
                    "현재 로그인한 관리자 계정은 삭제할 수 없습니다."
            );
        }

        ensureAdminCanBeDeactivated(account);

        Map<String, Long> referencesByTable = countEmployeeReferencesByTable(employeeId);
        long referenceCount = referencesByTable.values().stream().mapToLong(Long::longValue).sum();

        if (hasOnlyAutoJoinHistory(employeeId, referencesByTable, referenceCount)) {
            jdbcTemplate.update("DELETE FROM hist_employment WHERE employee_id = ?", employeeId);
        } else if (referenceCount > 0) {
            throw BusinessRuleException.badRequest(
                    "연결된 업무 또는 인사 이력이 "
                            + referenceCount
                            + "건 있어 완전 삭제할 수 없습니다. "
                            + "퇴사 처리를 이용해주세요."
            );
        }

        loginAccountRepo.delete(account);
        employeeRepo.delete(employee);
    }

    // =====================================================
    // 6. 직원 통합 상세정보 조회
    // =====================================================

    @Transactional(readOnly = true)
    public EmployeeDetailResponse getEmployeeDetail(
            String token,
            String employeeId
    ) {

        validateSuperAdmin(token);

        // 직원 기본정보 조회
        DimEmployee employee = employeeRepo.findById(employeeId)
                .orElseThrow(() ->
                        BusinessRuleException.badRequest(
                                "직원 정보를 찾을 수 없습니다."
                        )
                );

        // 직원 로그인 계정 조회
        SysLoginAccount account = loginAccountRepo
                .findByRefId(employeeId)
                .filter(a -> "직원".equals(a.getAccountType()))
                .orElse(null);

        // 회사 계정 정보
        EmployeeDetailResponse.AccountSummary accountSummary = null;

        if (account != null) {

            accountSummary =
                    EmployeeDetailResponse.AccountSummary.builder()
                            .accountId(account.getAccountId())
                            .email(account.getEmail())
                            .accountType(account.getAccountType())
                            .status(account.getStatus())
                            .role(account.getRole())
                            .lastLoginAt(account.getLastLoginAt())
                            .createdAt(account.getCreatedAt())
                            .build();
        }

        // 직원 기본정보 구성
        // 현재 조직 ID는 상세 응답에서 제외
        EmployeeDetailResponse.EmployeeInfo employeeInfo =
                EmployeeDetailResponse.EmployeeInfo.builder()
                        .employeeId(employee.getEmployeeId())
                        .name(employee.getName())
                        .birthDate(employee.getBirthDate())
                        .gender(employee.getGender())
                        .joinDate(employee.getJoinDate())
                        .resignDate(employee.getResignDate())
                        .employmentType(employee.getEmploymentType())
                        .positionId(employee.getPositionId())
                        .jobId(employee.getJobId())
                        .checkInStandard(employee.getCheckInStandard())
                        .build();

        // 직원별 인사 이력 조회
        List<EmployeeDetailResponse.EmploymentHistoryInfo> employmentHistory =
                new ArrayList<>();

        List<HistEmployment> historyList =
                employmentHistoryRepo
                        .findByEmployeeIdOrderByEventDateDesc(employeeId);

        Set<Long> historyOrgIds = new HashSet<>();
        Set<Long> historyPositionIds = new HashSet<>();
        Set<Long> historyJobIds = new HashSet<>();
        for (HistEmployment h : historyList) {
            historyOrgIds.add(h.getFromOrgId());
            historyOrgIds.add(h.getToOrgId());
            historyPositionIds.add(h.getFromPositionId());
            historyPositionIds.add(h.getToPositionId());
            historyJobIds.add(h.getFromJobId());
            historyJobIds.add(h.getToJobId());
        }
        Map<Long, String> historyOrgNames = masterNames.organizations(historyOrgIds);
        Map<Long, String> historyPositionNames = masterNames.positions(historyPositionIds);
        Map<Long, String> historyJobNames = masterNames.jobs(historyJobIds);

        for (HistEmployment history : historyList) {

            EmployeeDetailResponse.EmploymentHistoryInfo historyInfo =
                    EmployeeDetailResponse.EmploymentHistoryInfo.builder()
                            .historyId(history.getHistoryId())
                            .employeeId(history.getEmployeeId())
                            .eventType(history.getEventType())
                            .eventDate(history.getEventDate())
                            .fromOrgId(history.getFromOrgId())
                            .fromOrgName(
                                    historyOrgNames.get(history.getFromOrgId())
                            )
                            .toOrgId(history.getToOrgId())
                            .toOrgName(
                                    historyOrgNames.get(history.getToOrgId())
                            )
                            .fromPositionId(history.getFromPositionId())
                            .fromPositionName(
                                    historyPositionNames.get(history.getFromPositionId())
                            )
                            .toPositionId(history.getToPositionId())
                            .toPositionName(
                                    historyPositionNames.get(history.getToPositionId())
                            )
                            .fromJobId(history.getFromJobId())
                            .fromJobName(historyJobNames.get(history.getFromJobId()))
                            .toJobId(history.getToJobId())
                            .toJobName(historyJobNames.get(history.getToJobId()))
                            .terminationReasonCode(
                                    history.getTerminationReasonCode()
                            )
                            .terminationReasonName(
                                    findTerminationReasonName(
                                            history.getTerminationReasonCode()
                                    )
                            )
                            .createdAt(history.getCreatedAt())
                            .updatedAt(history.getUpdatedAt())
                            .build();

            employmentHistory.add(historyInfo);
        }

        // 직원 기본정보 변경 이력 조회
        List<EmployeeDetailResponse.ProfileHistoryInfo> profileHistory =
                new ArrayList<>();

        List<HistEmployeeProfile> profileRows = profileHistoryRepo.findByEmployeeIdOrderByHistoryIdDesc(employeeId);
        Map<String, String> changerNames = masterNames.employees(
                profileRows.stream().map(HistEmployeeProfile::getChangedBy).collect(Collectors.toSet()));

        for (HistEmployeeProfile history : profileRows) {

            profileHistory.add(
                    EmployeeDetailResponse.ProfileHistoryInfo.builder()
                            .historyId(history.getHistoryId())
                            .fieldName(history.getFieldName())
                            .oldValue(history.getOldValue())
                            .newValue(history.getNewValue())
                            .changedBy(history.getChangedBy())
                            .changedByName(changerNames.get(history.getChangedBy()))
                            .createdAt(history.getCreatedAt())
                            .build()
            );
        }

        // 현재 조직은 필요한 정보만 별도 DTO로 변환
        EmployeeDetailResponse.OrganizationSummary organizationSummary =
                organizationRepo.findById(employee.getOrgId())
                        .map(org ->
                                EmployeeDetailResponse.OrganizationSummary.builder()
                                        .orgName(org.getOrgName())
                                        .orgLevel(org.getOrgLevel())
                                        .orgType(org.getOrgType())
                                        .createdAt(org.getCreatedAt())
                                        .updatedAt(org.getUpdatedAt())
                                        .build()
                        )
                        .orElse(null);

        // 통합 응답 구성
        return EmployeeDetailResponse.builder()

                .employee(employeeInfo)

                .account(accountSummary)

                .organization(organizationSummary)

                .position(
                        positionRepo.findById(employee.getPositionId())
                                .map(DimPositionResponse::from)
                                .orElse(null)
                )

                .job(
                        jobRepo.findById(employee.getJobId())
                                .map(DimJobResponse::from)
                                .orElse(null)
                )

                .employmentHistory(employmentHistory)

                .profileHistory(profileHistory)

                .attendance(
                        ResponseNames.fillList(attendanceRepo
                                .findByEmployeeIdOrderByWorkDateDesc(
                                        employeeId
                                )
                                .stream()
                                .map(FactAttendanceResponse::from)
                                .toList())
                )

                .leaves(
                        ResponseNames.fillList(leaveRepo
                                .findByEmployeeIdOrderByStartDateDesc(
                                        employeeId
                                )
                                .stream()
                                .map(FactLeaveResponse::from)
                                .toList())
                )

                .overtime(
                        ResponseNames.fillList(overtimeRepo
                                .findByEmployeeIdOrderByWorkDateDesc(
                                        employeeId
                                )
                                .stream()
                                .map(FactOvertimeResponse::from)
                                .toList())
                )

                .training(
                        ResponseNames.fillList(trainingRepo
                                .findByEmployeeIdOrderByTrainingDateDesc(
                                        employeeId
                                )
                                .stream()
                                .map(FactTrainingResponse::from)
                                .toList())
                )

                .benefits(
                        ResponseNames.fillList(benefitRepo
                                .findByEmployeeIdOrderByUsedDateDesc(
                                        employeeId
                                )
                                .stream()
                                .map(FactBenefitResponse::from)
                                .toList())
                )

                .bonuses(
                        ResponseNames.fillList(bonusRepo
                                .findByEmployeeIdOrderByPaidDateDesc(
                                        employeeId
                                )
                                .stream()
                                .map(FactBonusResponse::from)
                                .toList())
                )

                .evaluations(
                        ResponseNames.fillList(evaluationRepo
                                .findByEmployeeIdOrderByEvalYearDesc(
                                        employeeId
                                )
                                .stream()
                                .map(FactPerformanceEvaluationResponse::from)
                                .toList())
                )

                .recruitment(
                        ResponseNames.fillList(recruitmentRepo
                                .findByEmployeeIdOrderByApplyDateDesc(
                                        employeeId
                                )
                                .stream()
                                .map(FactRecruitmentResponse::from)
                                .toList())
                )

                .storeSchedules(
                        ResponseNames.fillList(storeScheduleRepo
                                .findByEmployeeIdOrderByWorkDateDesc(
                                        employeeId
                                )
                                .stream()
                                .map(FactStoreEmployeeScheduleResponse::from)
                                .toList())
                )

                .build();
    }

    // =====================================================
    // 7. 인사 이력 퇴직 사유명 조회
    // =====================================================

    // 퇴직 사유 코드로 실제 사유명 조회
    private String findTerminationReasonName(String reasonCode) {

        if (reasonCode == null || reasonCode.isBlank()) {
            return null;
        }

        return terminationReasonRepo.findById(reasonCode)
                .map(reason -> reason.getReasonName())
                .orElse(null);
    }

    // =====================================================
    // 9. 직원 계정 조회
    // =====================================================

    private SysLoginAccount getEmployeeAccount(String employeeId) {

        return loginAccountRepo.findByRefId(employeeId)
                .filter(a -> "직원".equals(a.getAccountType()))
                .orElseThrow(() ->
                        BusinessRuleException.badRequest(
                                "직원 로그인 계정을 찾을 수 없습니다."
                        )
                );
    }

    // =====================================================
    // 10. 직원 목록 응답 구성
    // =====================================================

    private Map<String, Object> employeeAccountResponse(
            DimEmployee employee,
            SysLoginAccount account
    ) {

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("employeeId", account.getRefId());
        result.put("name", employee != null ? employee.getName() : account.getRefId());
        result.put("birthDate", employee != null ? employee.getBirthDate() : null);
        result.put("gender", employee != null ? employee.getGender() : null);
        result.put("email", account.getEmail());
        result.put("role", account.getRole());
        result.put("status", account.getStatus());
        result.put("lastLoginAt", account.getLastLoginAt());

        result.put(
                "joinDate",
                employee != null ? employee.getJoinDate() : null
        );

        result.put(
                "resignDate",
                employee != null ? employee.getResignDate() : null
        );

        result.put(
                "orgId",
                employee != null ? employee.getOrgId() : null
        );

        result.put(
                "positionId",
                employee != null ? employee.getPositionId() : null
        );

        result.put(
                "jobId",
                employee != null ? employee.getJobId() : null
        );

        result.put(
                "checkInStandard",
                employee != null ? employee.getCheckInStandard() : null
        );

        return result;
    }

    // =====================================================
    // 11. 직원 삭제 전 업무 데이터 참조 확인
    // =====================================================

    // 직원을 참조하는 {테이블, 컬럼}. 삭제 가능 여부 판단에 사용한다.
    private static final String[][] EMPLOYEE_REFERENCES = {
            {"fact_approval", "requester_id"},
            {"fact_approval_line", "approver_id"},

            {"dim_sales_org", "manager_employee_id"},

            {"fact_attendance", "employee_id"},
            {"fact_benefit", "employee_id"},
            {"fact_bonus", "employee_id"},
            {"fact_leave", "employee_id"},
            {"fact_overtime", "employee_id"},

            {"fact_performance_evaluation", "employee_id"},
            {"fact_performance_evaluation", "evaluator_employee_id"},

            {"fact_quality_inspection", "inspector_employee_id"},

            {"fact_recruitment", "employee_id"},
            {"fact_schedule", "employee_id"},
            {"fact_store_employee_schedule", "employee_id"},
            {"fact_training", "employee_id"},

            {"hist_employment", "employee_id"},
            {"hist_employee_profile", "employee_id"},
            {"hist_salary", "employee_id"},

            {"mart_sales_rep_performance", "employee_id"},
            {"sys_agent_query_log", "employee_id"}
    };

    // 테이블별 참조 건수 (같은 테이블의 여러 컬럼은 합산)
    private Map<String, Long> countEmployeeReferencesByTable(String employeeId) {

        Map<String, Long> countsByTable = new LinkedHashMap<>();

        for (String[] reference : EMPLOYEE_REFERENCES) {
            Long count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM " + reference[0] + " WHERE " + reference[1] + " = ?",
                    Long.class,
                    employeeId
            );
            countsByTable.merge(reference[0], count != null ? count : 0L, Long::sum);
        }

        return countsByTable;
    }

    // 등록 시 자동 생성되는 입사 이력만 남은 경우(잘못 만든 계정)인지 확인
    private boolean hasOnlyAutoJoinHistory(
            String employeeId,
            Map<String, Long> referencesByTable,
            long totalReferenceCount
    ) {
        long employmentCount = referencesByTable.getOrDefault("hist_employment", 0L);
        long profileCount = referencesByTable.getOrDefault("hist_employee_profile", 0L);
        long joinCount = employmentHistoryRepo.countByEmployeeIdAndEventType(employeeId, "입사");

        return employmentCount == joinCount
                && totalReferenceCount == employmentCount
                && profileCount == 0;
    }
    // =====================================================
    // 12. 마지막 슈퍼관리자 보호
    // =====================================================

    private void ensureAdminCanBeDeactivated(
            SysLoginAccount target
    ) {

        if (!AccountRole.SUPER_ADMIN.equals(target.getRole())
                || !"활성".equals(target.getStatus())) {
            return;
        }

        long activeAdminCount = loginAccountRepo.countByAccountTypeAndRoleAndStatus("직원", AccountRole.SUPER_ADMIN, "활성");

        if (activeAdminCount <= 1) {
            throw BusinessRuleException.badRequest(
                    "마지막 슈퍼관리자는 퇴사 또는 삭제할 수 없습니다."
            );
        }
    }

    // =====================================================
    // 13. 직원 역할 검증
    // =====================================================

    private void validateRole(String role) {

        if (role == null || !AccountRole.ALL.contains(role)) {

            throw BusinessRuleException.badRequest(
                    "올바르지 않은 직원 역할입니다."
            );
        }
    }

    // =====================================================
    // 14. 활성 직원 인증
    // =====================================================

    private SysLoginAccount validateEmployee(String token) {

        if (!jwtUtil.validateToken(token)) {
            throw BusinessRuleException.unauthorized(
                    "유효하지 않은 토큰입니다."
            );
        }

        String accountId =
                jwtUtil.getAccountIdFromToken(token);

        SysLoginAccount account = loginAccountRepo.findById(accountId)
                .orElseThrow(() ->
                        BusinessRuleException.unauthorized(
                                "계정을 찾을 수 없습니다."
                        )
                );

        if (!"직원".equals(account.getAccountType())
                || !"활성".equals(account.getStatus())) {

            throw BusinessRuleException.forbidden(
                    "활성화된 직원 계정만 접근할 수 있습니다."
            );
        }

        return account;
    }

    // =====================================================
    // 15. 슈퍼관리자 권한 검증
    // =====================================================

    private SysLoginAccount validateSuperAdmin(String token) {

        SysLoginAccount caller = validateEmployee(token);

        if (!AccountRole.SUPER_ADMIN.equals(caller.getRole())) {
            throw BusinessRuleException.forbidden(
                    "슈퍼관리자만 접근할 수 있습니다."
            );
        }

        return caller;
    }
}
