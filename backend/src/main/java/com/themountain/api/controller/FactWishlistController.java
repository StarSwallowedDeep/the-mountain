package com.themountain.api.controller;

import com.themountain.api.dto.crm.FactWishlistResponse;
import com.themountain.api.service.FactWishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 도메인: Q. 마케팅/CRM 퍼널
 * 테이블: fact_wishlist
 */

@RestController
@RequestMapping("/api/fact-wishlist")
@RequiredArgsConstructor
public class FactWishlistController {

    private final FactWishlistService service;

    @GetMapping
    public Page<FactWishlistResponse> list(Pageable pageable) {
        return service.list(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactWishlistResponse> get(@PathVariable Long id) {
        return service.get(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

}
