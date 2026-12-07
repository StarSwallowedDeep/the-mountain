package com.themountain.api.controller;

import com.themountain.api.dto.report.BudgetActualCalcResponse;
import com.themountain.api.service.BudgetAggregationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/finance/budget-actual")
@RequiredArgsConstructor
public class AdminBudgetActualController {

    private final BudgetAggregationService aggregationService;

    // 해당 연도 예산 실적·예산 대비 실적을 다시 계산한다 (기존 행은 삭제 후 재생성)
    @PostMapping("/calculate")
    public ResponseEntity<BudgetActualCalcResponse> calculate(@RequestParam int fiscalYear) {
        return ResponseEntity.ok(aggregationService.calculate(fiscalYear));
    }
}