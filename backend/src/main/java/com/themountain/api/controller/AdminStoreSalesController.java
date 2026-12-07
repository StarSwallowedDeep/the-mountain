package com.themountain.api.controller;

import com.themountain.api.dto.report.StoreSalesCalcResponse;
import com.themountain.api.service.StoreSalesAggregationService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/admin/store-ops/store-sales")
@RequiredArgsConstructor
public class AdminStoreSalesController {

    private final StoreSalesAggregationService aggregationService;

    // 해당 날짜 매장 매출을 다시 계산한다 (기존 행은 삭제 후 재생성)
    @PostMapping("/calculate")
    public ResponseEntity<StoreSalesCalcResponse> calculate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(aggregationService.calculate(date));
    }
}