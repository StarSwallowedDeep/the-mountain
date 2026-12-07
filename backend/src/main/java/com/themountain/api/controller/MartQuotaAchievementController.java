package com.themountain.api.controller;

import com.themountain.api.dto.report.MartQuotaAchievementResponse;
import com.themountain.api.service.MartReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** 통계·리포트 API. 기존 경로와 HTTP 메서드를 유지한다. */
@RestController
@RequestMapping("/api/mart-quota-achievement")
@RequiredArgsConstructor
public class MartQuotaAchievementController {
    private final MartReportService service;

    @GetMapping
    public Page<MartQuotaAchievementResponse> list(Pageable pageable) {
        return service.listMartQuotaAchievement(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MartQuotaAchievementResponse> get(@PathVariable Long id) {
        return service.getMartQuotaAchievement(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
