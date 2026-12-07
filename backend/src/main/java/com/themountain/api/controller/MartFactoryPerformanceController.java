package com.themountain.api.controller;

import com.themountain.api.dto.report.MartFactoryPerformanceResponse;
import com.themountain.api.service.MartReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** 통계·리포트 API. 공장 성과는 조회만 하고, 계산은 AdminFactoryPerformanceController 가 한다. */
@RestController
@RequestMapping("/api/mart-factory-performance")
@RequiredArgsConstructor
public class MartFactoryPerformanceController {
    private final MartReportService service;

    @GetMapping
    public Page<MartFactoryPerformanceResponse> list(Pageable pageable) {
        return service.listMartFactoryPerformance(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MartFactoryPerformanceResponse> get(@PathVariable Long id) {
        return service.getMartFactoryPerformance(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
