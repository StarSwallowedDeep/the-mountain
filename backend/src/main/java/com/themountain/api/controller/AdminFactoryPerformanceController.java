package com.themountain.api.controller;

import com.themountain.api.dto.report.FactoryPerformanceCalcResponse;
import com.themountain.api.service.FactoryPerformanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/production/factory-performance")
@RequiredArgsConstructor
public class AdminFactoryPerformanceController {

    private final FactoryPerformanceService factoryPerformanceService;

    // 해당 월 공장 성과를 생산 주문일 기준으로 다시 계산한다 (기존 행은 삭제 후 재생성)
    @PostMapping("/calculate")
    public ResponseEntity<FactoryPerformanceCalcResponse> calculate(@RequestParam String yearMonth) {
        return ResponseEntity.ok(factoryPerformanceService.calculate(yearMonth));
    }
}
