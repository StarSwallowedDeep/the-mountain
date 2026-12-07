package com.themountain.api.controller;

import com.themountain.api.controller.support.ControllerResponseSupport;
import com.themountain.api.dto.finance.FactCostCalculationRequest;
import com.themountain.api.dto.finance.FactCostCalculationResponse;
import com.themountain.api.service.FactCostCalculationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 도메인: D. 상품기획 / MD / 원가
 * 테이블: fact_cost_calculation
 */

@RestController
@RequestMapping("/api/fact-cost-calculation")
@RequiredArgsConstructor
public class FactCostCalculationController {

    private final FactCostCalculationService service;

    @GetMapping
    public Page<FactCostCalculationResponse> list(Pageable pageable) {
        return service.list(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactCostCalculationResponse> get(@PathVariable Long id) {
        return service.get(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactCostCalculationResponse create(@Valid @RequestBody FactCostCalculationRequest request) {
        return service.create(request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return ControllerResponseSupport.deleteIfExists(
                () -> service.existsById(id),
                () -> service.deleteById(id)
        );
    }

}
