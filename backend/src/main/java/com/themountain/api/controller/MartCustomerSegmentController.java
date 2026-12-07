package com.themountain.api.controller;

import com.themountain.api.dto.report.MartCustomerSegmentResponse;
import com.themountain.api.service.MartReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// 고객 스케줄러(CustomerScheduler)가 주기적으로 집계 — 수동 등록·삭제 없음(CODING_GUIDE 2-9-1)
/** 고객 세그먼트 조회 API. */
@RestController
@RequestMapping("/api/mart-customer-segment")
@RequiredArgsConstructor
public class MartCustomerSegmentController {
    private final MartReportService service;

    @GetMapping
    public Page<MartCustomerSegmentResponse> list(Pageable pageable) {
        return service.listMartCustomerSegment(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MartCustomerSegmentResponse> get(@PathVariable Long id) {
        return service.getMartCustomerSegment(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
