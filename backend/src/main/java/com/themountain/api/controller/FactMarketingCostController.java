package com.themountain.api.controller;

import com.themountain.api.dto.crm.FactMarketingCostRequest;
import com.themountain.api.dto.crm.FactMarketingCostResponse;
import com.themountain.api.service.CrmDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fact-marketing-cost")
@RequiredArgsConstructor
public class FactMarketingCostController {
    private final CrmDataService service;

    @GetMapping
    public Page<FactMarketingCostResponse> list(Pageable pageable) { return service.listMarketingCosts(pageable); }

    @GetMapping("/{id}")
    public ResponseEntity<FactMarketingCostResponse> get(@PathVariable Long id) {
        return service.getMarketingCost(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactMarketingCostResponse create(@Valid @RequestBody FactMarketingCostRequest request) { return service.createMarketingCost(request); }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!service.deleteMarketingCost(id)) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }
}
