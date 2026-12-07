package com.themountain.api.controller;

import com.themountain.api.dto.crm.FactWebVisitRequest;
import com.themountain.api.dto.crm.FactWebVisitResponse;
import com.themountain.api.service.FactWebVisitService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 도메인: Q. 마케팅/CRM 퍼널
 * 테이블: fact_web_visit
 */

@RestController
@RequestMapping("/api/fact-web-visit")
@RequiredArgsConstructor
public class FactWebVisitController {

    private final FactWebVisitService service;

    @GetMapping
    public Page<FactWebVisitResponse> list(Pageable pageable) {
        return service.list(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactWebVisitResponse> get(@PathVariable Long id) {
        return service.get(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactWebVisitResponse create(@Valid @RequestBody FactWebVisitRequest request) {
        return service.create(request);
    }

}
