package com.themountain.api.controller;

import com.themountain.api.dto.crm.FactCartResponse;
import com.themountain.api.service.FactCartService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 도메인: Q. 마케팅/CRM 퍼널
 * 테이블: fact_cart
 */

@RestController
@RequestMapping("/api/fact-cart")
@RequiredArgsConstructor
public class FactCartController {

    private final FactCartService service;

    @GetMapping
    public Page<FactCartResponse> list(Pageable pageable) {
        return service.list(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactCartResponse> get(@PathVariable Long id) {
        return service.get(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

}
