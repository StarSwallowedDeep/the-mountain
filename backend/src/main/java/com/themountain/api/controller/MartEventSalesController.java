package com.themountain.api.controller;

import com.themountain.api.dto.report.MartEventSalesResponse;
import com.themountain.api.service.MartReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** 통계·리포트 API. 기존 경로와 HTTP 메서드를 유지한다. */
@RestController
@RequestMapping("/api/mart-event-sales")
@RequiredArgsConstructor
public class MartEventSalesController {
    private final MartReportService service;

    @GetMapping
    public Page<MartEventSalesResponse> list(Pageable pageable) {
        return service.listMartEventSales(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MartEventSalesResponse> get(@PathVariable Long id) {
        return service.getMartEventSales(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
