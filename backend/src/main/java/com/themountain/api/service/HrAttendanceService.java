package com.themountain.api.service;

import com.themountain.api.service.support.ResponseNames;

import com.themountain.api.exception.BusinessRuleException;

import com.themountain.api.dto.hr.FactAttendanceRequest;
import com.themountain.api.dto.hr.FactAttendanceResponse;
import com.themountain.api.entity.DimEmployee;
import com.themountain.api.entity.FactAttendance;
import com.themountain.api.repository.DimEmployeeRepository;
import com.themountain.api.repository.FactAttendanceRepository;
import com.themountain.api.service.support.MasterCrudSupport;
import com.themountain.api.service.support.MasterReferences;
import com.themountain.api.service.support.PageDefaults;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;

/**
 * HR 운영 데이터 조회·등록·상태 처리를 담당한다.
 * 기존 API 계약과 근태/인사 이력 업무 규칙을 유지한다.
 */

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HrAttendanceService {
    private static final LocalTime DEFAULT_CHECK_IN_STANDARD = LocalTime.of(9, 0);
    private final DimEmployeeRepository employeeRepository;
    private final FactAttendanceRepository attendanceRepository;
    private final MasterReferences refs;

    public Page<FactAttendanceResponse> listAttendance(String employeeId, Pageable pageable) {
        if (employeeId == null || employeeId.isBlank()) {
            return ResponseNames.fillPage(attendanceRepository.findAll(pageable).map(FactAttendanceResponse::from));
        }
        return ResponseNames.fillPage(attendanceRepository
                .findByEmployeeId(employeeId, PageDefaults.newestFirst(pageable, "attendanceId"))
                .map(FactAttendanceResponse::from));
    }

    public Optional<FactAttendanceResponse> getAttendance(Long id) {
        return ResponseNames.fillOptional(attendanceRepository.findById(id).map(FactAttendanceResponse::from));
    }

    @Transactional
    public FactAttendanceResponse createAttendance(FactAttendanceRequest request) {
        refs.employee(request.getEmployeeId());
        checkDuplicateWorkDate(request, null);
        LocalDateTime now = LocalDateTime.now();
        FactAttendance entity = request.toEntity();
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        entity.setCheckInStandard(currentCheckInStandard(entity.getEmployeeId()));
        return ResponseNames.fillOne(FactAttendanceResponse.from(attendanceRepository.save(entity)));
    }

    @Transactional
    public Optional<FactAttendanceResponse> updateAttendance(Long id, FactAttendanceRequest request) {
        refs.employee(request.getEmployeeId());
        checkDuplicateWorkDate(request, id);
        return ResponseNames.fillOptional(MasterCrudSupport.update(attendanceRepository, id, request, FactAttendance::new, FactAttendance::setAttendanceId, FactAttendanceResponse::from));
    }

    @Transactional
    public boolean deleteAttendance(Long id) {
        return MasterCrudSupport.delete(attendanceRepository, id);
    }

    private void checkDuplicateWorkDate(FactAttendanceRequest request, Long excludeId) {
        if (request.getWorkDate() == null) return;
        boolean duplicated = excludeId == null
                ? attendanceRepository.existsByEmployeeIdAndWorkDate(request.getEmployeeId(), request.getWorkDate())
                : attendanceRepository.existsByEmployeeIdAndWorkDateAndAttendanceIdNot(
                        request.getEmployeeId(), request.getWorkDate(), excludeId);
        if (duplicated) {
            throw BusinessRuleException.badRequest("해당 날짜의 근태 기록이 이미 있습니다.");
        }
    }

    @Transactional
    public FactAttendanceResponse checkIn(String employeeId) {
        if (employeeId == null || employeeId.isBlank()) {
            throw BusinessRuleException.badRequest("직원 ID가 필요합니다.");
        }
        LocalDate today = LocalDate.now();
        if (attendanceRepository.findByEmployeeIdAndWorkDate(employeeId, today).isPresent()) {
            throw BusinessRuleException.badRequest("오늘 이미 출근 처리되었습니다.");
        }
        LocalTime standard = currentCheckInStandard(employeeId);
        LocalDateTime now = LocalDateTime.now();
        FactAttendance attendance = new FactAttendance();
        attendance.setEmployeeId(employeeId);
        attendance.setWorkDate(today);
        attendance.setCheckIn(now);
        attendance.setCheckInStandard(standard);
        attendance.setStatus(now.toLocalTime().isAfter(standard) ? "지각" : "정상");
        attendance.setCreatedAt(now);
        attendance.setUpdatedAt(now);
        return ResponseNames.fillOne(FactAttendanceResponse.from(attendanceRepository.save(attendance)));
    }

    @Transactional
    public FactAttendanceResponse checkOut(String employeeId) {
        if (employeeId == null || employeeId.isBlank()) {
            throw BusinessRuleException.badRequest("직원 ID가 필요합니다.");
        }
        LocalDate today = LocalDate.now();
        FactAttendance attendance = attendanceRepository.findByEmployeeIdAndWorkDate(employeeId, today)
                .orElseThrow(() -> BusinessRuleException.badRequest("오늘 출근 기록이 없습니다."));
        if (attendance.getCheckOut() != null) {
            throw BusinessRuleException.badRequest("오늘 이미 퇴근 처리되었습니다.");
        }
        LocalDateTime now = LocalDateTime.now();
        attendance.setCheckOut(now);
        attendance.setUpdatedAt(now);
        return ResponseNames.fillOne(FactAttendanceResponse.from(attendanceRepository.save(attendance)));
    }

    private LocalTime currentCheckInStandard(String employeeId) {
        return employeeRepository.findById(employeeId)
                .map(DimEmployee::getCheckInStandard)
                .orElse(DEFAULT_CHECK_IN_STANDARD);
    }
}
