package com.themountain.api.controller;

import com.themountain.api.dto.hr.SnapHeadcountGenerateResponse;
import com.themountain.api.service.HrHeadcountSnapshotService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/hr/headcount-snapshot")
@RequiredArgsConstructor
public class AdminHeadcountSnapshotController {

    private final HrHeadcountSnapshotService snapshotService;

    // 기준일의 인원현황 스냅샷을 다시 만든다 (같은 날짜의 기존 행은 교체)
    @PostMapping("/generate")
    public ResponseEntity<SnapHeadcountGenerateResponse> generate(@RequestParam String snapshotDate) {
        return ResponseEntity.ok(snapshotService.generate(snapshotDate));
    }
}
