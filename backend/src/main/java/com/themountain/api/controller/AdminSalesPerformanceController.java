package com.themountain.api.controller;

import com.themountain.api.dto.report.SalesPerformanceCalcResponse;
import com.themountain.api.service.SalesPlanningAggregationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/sales/performance")
@RequiredArgsConstructor
public class AdminSalesPerformanceController {

    private final SalesPlanningAggregationService aggregationService;

    // 해당 월 목표 달성률·담당자 성과를 다시 계산한다 (기존 행은 삭제 후 재생성)
    @PostMapping("/calculate")
    public ResponseEntity<SalesPerformanceCalcResponse> calculate(@RequestParam String yearMonth) {
        return ResponseEntity.ok(aggregationService.calculate(yearMonth));
    }
}