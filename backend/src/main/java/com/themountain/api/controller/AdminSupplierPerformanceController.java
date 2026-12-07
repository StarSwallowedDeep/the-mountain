package com.themountain.api.controller;

import com.themountain.api.dto.report.SupplierPerformanceCalcResponse;
import com.themountain.api.service.SupplierPerformanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/purchase/supplier-performance")
@RequiredArgsConstructor
public class AdminSupplierPerformanceController {

    private final SupplierPerformanceService supplierPerformanceService;

    // 해당 월 공급업체 성과를 입고월 기준으로 다시 계산한다 (기존 행은 삭제 후 재생성)
    @PostMapping("/calculate")
    public ResponseEntity<SupplierPerformanceCalcResponse> calculate(@RequestParam String yearMonth) {
        return ResponseEntity.ok(supplierPerformanceService.calculate(yearMonth));
    }
}
