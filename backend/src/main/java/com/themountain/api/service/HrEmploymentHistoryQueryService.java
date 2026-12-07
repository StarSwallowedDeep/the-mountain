package com.themountain.api.service;

import com.themountain.api.dto.admin.EmploymentHistoryResponse;
import com.themountain.api.dto.hr.HistEmploymentResponse;
import com.themountain.api.entity.HistEmployment;
import com.themountain.api.repository.HistEmploymentRepository;
import com.themountain.api.service.support.MasterNames;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * HR 운영 데이터 조회·등록·상태 처리를 담당한다.
 * 기존 API 계약과 근태/인사 이력 업무 규칙을 유지한다.
 */

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HrEmploymentHistoryQueryService {
    private final MasterNames masterNames;
    private final HistEmploymentRepository employmentRepository;

    public Page<EmploymentHistoryResponse> listEmploymentHistory(Pageable pageable) {
        Page<HistEmployment> page = employmentRepository.findAll(pageable);
        List<HistEmployment> rows = page.getContent();
        Map<Long, String> orgs = masterNames.organizations(collect(rows, h -> h.getFromOrgId(), h -> h.getToOrgId()));
        Map<Long, String> positions = masterNames.positions(collect(rows, h -> h.getFromPositionId(), h -> h.getToPositionId()));
        Map<Long, String> jobs = masterNames.jobs(collect(rows, h -> h.getFromJobId(), h -> h.getToJobId()));
        Map<String, String> employees = masterNames.employees(rows.stream().map(HistEmployment::getEmployeeId).collect(Collectors.toSet()));
        return page.map(h -> toEmploymentHistoryResponse(h, orgs, positions, jobs, employees));
    }

    public Optional<HistEmploymentResponse> getEmploymentHistory(Long id) {
        return employmentRepository.findById(id).map(HistEmploymentResponse::from);
    }

    @SafeVarargs
    private static Set<Long> collect(List<HistEmployment> rows, Function<HistEmployment, Long>... getters) {
        Set<Long> ids = new HashSet<>();
        for (HistEmployment h : rows) {
            for (Function<HistEmployment, Long> g : getters) {
                Long id = g.apply(h);
                if (id != null) ids.add(id);
            }
        }
        return ids;
    }

    private EmploymentHistoryResponse toEmploymentHistoryResponse(HistEmployment history, Map<Long, String> orgs,
            Map<Long, String> positions, Map<Long, String> jobs, Map<String, String> employees) {
        String employeeName = employees.getOrDefault(history.getEmployeeId(), history.getEmployeeId());
        String fromOrgName = orgs.get(history.getFromOrgId());
        String toOrgName = orgs.get(history.getToOrgId());
        String fromPositionName = positions.get(history.getFromPositionId());
        String toPositionName = positions.get(history.getToPositionId());
        String fromJobName = jobs.get(history.getFromJobId());
        String toJobName = jobs.get(history.getToJobId());
        return EmploymentHistoryResponse.builder()
                .historyId(history.getHistoryId())
                .employeeId(history.getEmployeeId()).employeeName(employeeName)
                .eventType(history.getEventType()).eventDate(history.getEventDate())
                .fromOrgId(history.getFromOrgId()).fromOrgName(fromOrgName)
                .toOrgId(history.getToOrgId()).toOrgName(toOrgName)
                .fromPositionId(history.getFromPositionId()).fromPositionName(fromPositionName)
                .toPositionId(history.getToPositionId()).toPositionName(toPositionName)
                .fromJobId(history.getFromJobId()).fromJobName(fromJobName)
                .toJobId(history.getToJobId()).toJobName(toJobName)
                .terminationReasonCode(history.getTerminationReasonCode())
                .createdAt(history.getCreatedAt()).updatedAt(history.getUpdatedAt()).build();
    }
}
