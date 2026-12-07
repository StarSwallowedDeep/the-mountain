package com.themountain.api.service;

import com.themountain.api.service.support.ResponseNames;

import com.themountain.api.dto.groupware.FactScheduleRequest;
import com.themountain.api.dto.groupware.FactScheduleResponse;
import com.themountain.api.entity.FactSchedule;
import com.themountain.api.repository.FactScheduleRepository;
import com.themountain.api.service.support.MasterCrudSupport;
import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.DimEmployee;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.DimEmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

/** 그룹웨어 일정 조회 및 등록·수정·삭제 업무를 담당한다. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GroupwareScheduleService {
    private final FactScheduleRepository repository;
    private final DimEmployeeRepository employeeRepository;

    public Page<FactScheduleResponse> list(Pageable pageable) {
        return ResponseNames.fillPage(repository.findAll(pageable).map(FactScheduleResponse::from));
    }

    public List<FactScheduleResponse> monthly(int year, int month) {
        YearMonth ym = YearMonth.of(year, month);
        LocalDate firstDay = ym.atDay(1);
        LocalDate lastDay = ym.atEndOfMonth();
        return ResponseNames.fillList(repository.findByMonthRange(firstDay, lastDay).stream()
                .map(FactScheduleResponse::from).toList());
    }

    public Optional<FactScheduleResponse> get(Long id) {
        return ResponseNames.fillOptional(repository.findById(id).map(FactScheduleResponse::from));
    }

    @Transactional
    public FactScheduleResponse create(FactScheduleRequest request, String me) {
        validateTimes(request);
        FactSchedule entity = request.toEntity();
        entity.setEmployeeId(me);
        entity.setOrgId(employeeOf(me).getOrgId());
        LocalDateTime now = LocalDateTime.now();
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        return ResponseNames.fillOne(FactScheduleResponse.from(repository.save(entity)));
    }

    @Transactional
    public Optional<FactScheduleResponse> update(Long id, FactScheduleRequest request, String me) {
        validateTimes(request);
        DimEmployee employee = employeeOf(me);
        return ResponseNames.fillOptional(repository.findById(id).map(entity -> {
            assertOwner(entity, me, "수정");
            DtoEntityMapper.copyAllProperties(request, entity, "createdAt");
            entity.setScheduleId(id);
            entity.setOrgId(employee.getOrgId());
            entity.setUpdatedAt(LocalDateTime.now());
            return FactScheduleResponse.from(repository.save(entity));
        }));
    }

    // 시간은 둘 다 입력하거나 둘 다 비워야 하고, 같은 날이면 종료 시각이 시작 시각보다 늦어야 한다.
    private void validateTimes(FactScheduleRequest request) {
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw BusinessRuleException.badRequest("종료일은 시작일보다 빠를 수 없습니다.");
        }
        if ((request.getStartTime() == null) != (request.getEndTime() == null)) {
            throw BusinessRuleException.badRequest("시작 시간과 종료 시간은 함께 입력해야 합니다.");
        }
        if (request.getStartTime() != null && request.getStartDate().equals(request.getEndDate())
                && !request.getEndTime().isAfter(request.getStartTime())) {
            throw BusinessRuleException.badRequest("종료 시간은 시작 시간보다 늦어야 합니다.");
        }
    }

    // 직원은 입력받지 않고 로그인한 직원 본인이며, 조직은 그 직원의 소속 조직으로 채운다.
    private DimEmployee employeeOf(String employeeId) {
        return employeeRepository.findById(employeeId)
                .orElseThrow(() -> BusinessRuleException.badRequest("로그인한 직원을 찾을 수 없습니다."));
    }

    // 일정의 주인은 employeeId 이고, 수정·삭제는 본인 일정만 가능하다.
    private void assertOwner(FactSchedule entity, String me, String action) {
        if (!me.equals(entity.getEmployeeId())) {
            throw BusinessRuleException.forbidden("본인의 일정만 " + action + "할 수 있습니다.");
        }
    }

    @Transactional
    public boolean delete(Long id, String me) {
        repository.findById(id).ifPresent(entity -> assertOwner(entity, me, "삭제"));
        return MasterCrudSupport.delete(repository, id);
    }
}
