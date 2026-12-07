package com.themountain.api.controller;

import com.themountain.api.dto.report.ProfitLossCalcResponse;
import com.themountain.api.service.ProfitLossService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/finance/profit-loss")
@RequiredArgsConstructor
public class AdminProfitLossController {

    private final ProfitLossService profitLossService;

    // 해당 월 손익계산서를 확정 전표 기준으로 다시 계산한다 (기존 행은 삭제 후 재생성)
    @PostMapping("/calculate")
    public ResponseEntity<ProfitLossCalcResponse> calculate(@RequestParam String yearMonth) {
        return ResponseEntity.ok(profitLossService.calculate(yearMonth));
    }
}
