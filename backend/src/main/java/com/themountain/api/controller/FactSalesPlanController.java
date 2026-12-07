package com.themountain.api.controller;

import com.themountain.api.controller.support.ControllerResponseSupport;
import com.themountain.api.dto.finance.FactSalesPlanRequest;
import com.themountain.api.dto.finance.FactSalesPlanResponse;
import com.themountain.api.service.FactSalesPlanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 도메인: B. 영업기획 / 영업관리
 * 테이블: fact_sales_plan
 */

@RestController
@RequestMapping("/api/fact-sales-plan")
@RequiredArgsConstructor
public class FactSalesPlanController {

    private final FactSalesPlanService service;

    @GetMapping
    public Page<FactSalesPlanResponse> list(Pageable pageable) {
        return service.list(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactSalesPlanResponse> get(@PathVariable Long id) {
        return service.get(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactSalesPlanResponse create(@Valid @RequestBody FactSalesPlanRequest request) {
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
