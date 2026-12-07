package com.themountain.api.controller;

import com.themountain.api.dto.report.MartProfitLossResponse;
import com.themountain.api.service.MartReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** 통계·리포트 API. 기존 경로와 HTTP 메서드를 유지한다. */
@RestController
@RequestMapping("/api/mart-profit-loss")
@RequiredArgsConstructor
public class MartProfitLossController {
    private final MartReportService service;

    @GetMapping
    public Page<MartProfitLossResponse> list(Pageable pageable,
                                             @RequestParam(required = false) String yearMonth,
                                             @RequestParam(required = false) Long orgId) {
        return service.listMartProfitLoss(pageable, yearMonth, orgId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MartProfitLossResponse> get(@PathVariable Long id) {
        return service.getMartProfitLoss(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
