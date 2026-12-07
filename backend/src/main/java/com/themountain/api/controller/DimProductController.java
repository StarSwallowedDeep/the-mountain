package com.themountain.api.controller;

import com.themountain.api.dto.masterdata.DimProductResponse;
import com.themountain.api.service.DimProductReadService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dim-product")
@RequiredArgsConstructor
public class DimProductController {
    private final DimProductReadService service;

    @GetMapping
    public Page<DimProductResponse> list(Pageable pageable) { return service.list(pageable); }

    @GetMapping("/{id}")
    public ResponseEntity<DimProductResponse> get(@PathVariable String id) {
        return service.get(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
