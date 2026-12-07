package com.themountain.api.controller;

import com.themountain.api.dto.crm.FactProductViewRequest;
import com.themountain.api.dto.crm.FactProductViewResponse;
import com.themountain.api.service.FactProductViewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 도메인: Q. 마케팅/CRM 퍼널
 * 테이블: fact_product_view
 */

@RestController
@RequestMapping("/api/fact-product-view")
@RequiredArgsConstructor
public class FactProductViewController {

    private final FactProductViewService service;

    @GetMapping
    public Page<FactProductViewResponse> list(Pageable pageable) {
        return service.list(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactProductViewResponse> get(@PathVariable Long id) {
        return service.get(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactProductViewResponse create(@Valid @RequestBody FactProductViewRequest request) {
        return service.create(request);
    }

}
