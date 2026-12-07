package com.themountain.api.controller;

import com.themountain.api.dto.hr.SnapHeadcountResponse;
import com.themountain.api.service.HrDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** 인원 스냅샷 조회 API. 데이터는 HrHeadcountSnapshotService가 월말 기준으로 자동 생성한다. */
@RestController
@RequestMapping("/api/snap-headcount")
@RequiredArgsConstructor
public class SnapHeadcountController {
    private final HrDataService service;

    @GetMapping
    public Page<SnapHeadcountResponse> list(Pageable pageable) { return service.listHeadcountSnapshots(pageable); }

    @GetMapping("/{id}")
    public ResponseEntity<SnapHeadcountResponse> get(@PathVariable Long id) {
        return service.getHeadcountSnapshot(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}