package com.themountain.api.controller;

import com.themountain.api.dto.hr.LaborCostActualCalcResponse;
import com.themountain.api.dto.hr.LaborCostFormulaResponse;
import com.themountain.api.service.LaborCostActualService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/hr/labor-cost-actual")
@RequiredArgsConstructor
public class AdminLaborCostActualController {

    private final LaborCostActualService laborCostActualService;

    // 해당 월의 인건비 실적을 다시 계산한다 (기존 자동 계산 행은 교체)
    @PostMapping("/calculate")
    public ResponseEntity<LaborCostActualCalcResponse> calculate(@RequestParam String yearMonth) {
        return ResponseEntity.ok(laborCostActualService.calculate(yearMonth));
    }

    // 계산식과 적용 요율 (연도 생략 시 올해)
    @GetMapping("/formula")
    public ResponseEntity<LaborCostFormulaResponse> formula(@RequestParam(required = false) Integer year) {
        return ResponseEntity.ok(laborCostActualService.formula(year));
    }
}
