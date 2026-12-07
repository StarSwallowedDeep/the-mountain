package com.themountain.api.controller;

import com.themountain.api.dto.report.MartSupplierPerformanceResponse;
import com.themountain.api.service.MartReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** 공급업체 성과 조회 전용 API(자동 집계). 수동 등록·삭제는 없다. */
@RestController
@RequestMapping("/api/mart-supplier-performance")
@RequiredArgsConstructor
public class MartSupplierPerformanceController {
    private final MartReportService service;

    @GetMapping
    public Page<MartSupplierPerformanceResponse> list(Pageable pageable, @RequestParam(required = false) String yearMonth) {
        return service.listMartSupplierPerformance(pageable, yearMonth);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MartSupplierPerformanceResponse> get(@PathVariable Long id) {
        return service.getMartSupplierPerformance(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
