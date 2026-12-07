package com.themountain.api.controller;

import com.themountain.api.dto.admin.EmploymentHistoryResponse;
import com.themountain.api.dto.hr.HistEmploymentResponse;
import com.themountain.api.service.HrDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** 인사 이력 조회 API. 조회 응답 매핑은 서비스에서 담당한다. */
@RestController
@RequestMapping("/api/hist-employment")
@RequiredArgsConstructor
public class HistEmploymentController {
    private final HrDataService service;

    @GetMapping
    public Page<EmploymentHistoryResponse> list(Pageable pageable) {
        return service.listEmploymentHistory(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<HistEmploymentResponse> get(@PathVariable Long id) {
        return service.getEmploymentHistory(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
