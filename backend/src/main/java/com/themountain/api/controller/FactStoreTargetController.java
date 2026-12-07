package com.themountain.api.controller;

import com.themountain.api.dto.store.FactStoreTargetResponse;
import com.themountain.api.dto.store.FactStoreTargetRequest;
import com.themountain.api.service.StoreOperationsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** 매장 운영 데이터 API. 기존 URL과 등록·조회·삭제 기능을 유지한다. */
@RestController
@RequestMapping("/api/fact-store-target")
@RequiredArgsConstructor
public class FactStoreTargetController {
    private final StoreOperationsService service;

    @GetMapping
    public Page<FactStoreTargetResponse> list(Pageable pageable) {
        return service.listFactStoreTarget(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactStoreTargetResponse> get(@PathVariable Long id) {
        return service.getFactStoreTarget(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactStoreTargetResponse create(@Valid @RequestBody FactStoreTargetRequest request) {
        return service.createFactStoreTarget(request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.deleteFactStoreTarget(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
