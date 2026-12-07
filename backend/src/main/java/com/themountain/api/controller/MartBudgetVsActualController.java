package com.themountain.api.controller;

import com.themountain.api.dto.report.MartBudgetVsActualResponse;
import com.themountain.api.service.MartReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** 통계·리포트 API. 기존 경로와 HTTP 메서드를 유지한다. */
@RestController
@RequestMapping("/api/mart-budget-vs-actual")
@RequiredArgsConstructor
public class MartBudgetVsActualController {
    private final MartReportService service;

    @GetMapping
    public Page<MartBudgetVsActualResponse> list(Pageable pageable) {
        return service.listMartBudgetVsActual(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MartBudgetVsActualResponse> get(@PathVariable Long id) {
        return service.getMartBudgetVsActual(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
