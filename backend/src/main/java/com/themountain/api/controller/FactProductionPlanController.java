package com.themountain.api.controller;

import com.themountain.api.dto.production.FactProductionPlanRequest;
import com.themountain.api.dto.production.FactProductionPlanResponse;
import com.themountain.api.service.ProductionDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fact-production-plan")
@RequiredArgsConstructor
public class FactProductionPlanController {
    private final ProductionDataService service;

    @GetMapping
    public Page<FactProductionPlanResponse> list(Pageable pageable) {
        return service.listPlans(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactProductionPlanResponse> get(@PathVariable Long id) {
        return service.getPlan(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactProductionPlanResponse create(@Valid @RequestBody FactProductionPlanRequest request) {
        return service.createPlan(request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.deletePlan(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
