package com.themountain.api.controller;

import com.themountain.api.dto.crm.FactAdPerformanceRequest;
import com.themountain.api.dto.crm.FactAdPerformanceResponse;
import com.themountain.api.service.CrmDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fact-ad-performance")
@RequiredArgsConstructor
public class FactAdPerformanceController {
    private final CrmDataService service;

    @GetMapping
    public Page<FactAdPerformanceResponse> list(Pageable pageable) { return service.listAdPerformance(pageable); }

    @GetMapping("/{id}")
    public ResponseEntity<FactAdPerformanceResponse> get(@PathVariable Long id) {
        return service.getAdPerformance(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactAdPerformanceResponse create(@Valid @RequestBody FactAdPerformanceRequest request) { return service.createAdPerformance(request); }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!service.deleteAdPerformance(id)) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }
}
