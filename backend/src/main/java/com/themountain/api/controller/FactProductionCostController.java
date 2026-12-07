package com.themountain.api.controller;

import com.themountain.api.dto.production.FactProductionCostRequest;
import com.themountain.api.dto.production.FactProductionCostResponse;
import com.themountain.api.service.ProductionDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fact-production-cost")
@RequiredArgsConstructor
public class FactProductionCostController {
    private final ProductionDataService service;

    @GetMapping
    public Page<FactProductionCostResponse> list(Pageable pageable) {
        return service.listCosts(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactProductionCostResponse> get(@PathVariable Long id) {
        return service.getCost(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactProductionCostResponse create(@Valid @RequestBody FactProductionCostRequest request) {
        return service.createCost(request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.deleteCost(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
