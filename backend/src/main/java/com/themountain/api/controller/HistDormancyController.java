package com.themountain.api.controller;

import com.themountain.api.dto.crm.HistDormancyResponse;
import com.themountain.api.service.CrmDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** HistDormancy 조회 API. 조회 결과는 Response DTO로 반환한다. */
@RestController
@RequestMapping("/api/hist-dormancy")
@RequiredArgsConstructor
public class HistDormancyController {
    private final CrmDataService service;

    @GetMapping
    public Page<HistDormancyResponse> list(Pageable pageable) { return service.listDormancyHistory(pageable); }

    @GetMapping("/{id}")
    public ResponseEntity<HistDormancyResponse> get(@PathVariable Long id) {
        return service.getDormancyHistory(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
