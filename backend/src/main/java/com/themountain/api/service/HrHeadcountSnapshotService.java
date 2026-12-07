package com.themountain.api.service;

import com.themountain.api.service.support.ResponseNames;

import com.themountain.api.dto.hr.SnapHeadcountGenerateResponse;
import com.themountain.api.dto.hr.SnapHeadcountResponse;
import com.themountain.api.entity.DimEmployee;
import com.themountain.api.entity.SnapHeadcount;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.DimEmployeeRepository;
import com.themountain.api.repository.SnapHeadcountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 인원현황 스냅샷 조회와 자동 생성.
 * 기준일(보통 월말)에 재직 중인 직원을 조직·직급·직무별로 세어 저장한다.
 * 재직 판정: 입사일 <= 기준일 이고, 퇴사일이 없거나 퇴사일 >= 기준일 (퇴사일 당일까지 재직으로 본다).
 * 조직·직급·직무는 직원의 현재 값을 쓴다(소속 변경 이력은 반영하지 않는다).
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HrHeadcountSnapshotService {
    private final DimEmployeeRepository employeeRepository;
    private final SnapHeadcountRepository headcountRepository;

    public Page<SnapHeadcountResponse> listHeadcountSnapshots(Pageable p) { return ResponseNames.fillPage(headcountRepository.findAll(p).map(SnapHeadcountResponse::from)); }

    public Optional<SnapHeadcountResponse> getHeadcountSnapshot(Long id) { return ResponseNames.fillOptional(headcountRepository.findById(id).map(SnapHeadcountResponse::from)); }

    // 기준일의 스냅샷을 다시 만든다 (같은 날짜의 기존 행은 삭제 후 재생성)
    @Transactional
    public SnapHeadcountGenerateResponse generate(String snapshotDateText) {
        LocalDate date = parse(snapshotDateText);
        if (date.isAfter(LocalDate.now())) {
            throw BusinessRuleException.badRequest("미래 날짜의 스냅샷은 만들 수 없습니다.");
        }

        List<DimEmployee> employed = employeeRepository.findEmployedOn(date);
        Map<String, Integer> counts = new LinkedHashMap<>();
        int excluded = 0;
        for (DimEmployee e : employed) {
            if (e.getOrgId() == null || e.getPositionId() == null || e.getJobId() == null) {
                excluded++;
                continue;
            }
            counts.merge(e.getOrgId() + "|" + e.getPositionId() + "|" + e.getJobId(), 1, Integer::sum);
        }

        headcountRepository.deleteBySnapshotDate(date);
        headcountRepository.flush();

        LocalDateTime now = LocalDateTime.now();
        int total = 0;
        for (Map.Entry<String, Integer> en : counts.entrySet()) {
            String[] k = en.getKey().split("\\|");
            SnapHeadcount row = new SnapHeadcount();
            row.setSnapshotDate(date);
            row.setOrgId(Long.valueOf(k[0]));
            row.setPositionId(Long.valueOf(k[1]));
            row.setJobId(Long.valueOf(k[2]));
            row.setHeadcount(en.getValue());
            row.setCreatedAt(now);
            row.setUpdatedAt(now);
            headcountRepository.save(row);
            total += en.getValue();
        }

        return SnapHeadcountGenerateResponse.builder()
                .snapshotDate(date)
                .employeeCount(employed.size())
                .groupCount(counts.size())
                .totalHeadcount(total)
                .excludedCount(excluded)
                .build();
    }

    private LocalDate parse(String text) {
        if (text == null || text.isBlank()) {
            throw BusinessRuleException.badRequest("스냅샷 기준일(YYYY-MM-DD)이 필요합니다.");
        }
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeException ex) {
            throw BusinessRuleException.badRequest("기준일 형식이 올바르지 않습니다. (예: 2026-10-31)");
        }
    }
}
