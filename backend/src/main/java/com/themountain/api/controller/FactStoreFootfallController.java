package com.themountain.api.controller;

import com.themountain.api.dto.store.FactStoreFootfallResponse;
import com.themountain.api.dto.store.FactStoreFootfallRequest;
import com.themountain.api.service.StoreOperationsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** 매장 운영 데이터 API. 기존 URL과 등록·조회·삭제 기능을 유지한다. */
@RestController
@RequestMapping("/api/fact-store-footfall")
@RequiredArgsConstructor
public class FactStoreFootfallController {
    private final StoreOperationsService service;

    @GetMapping
    public Page<FactStoreFootfallResponse> list(Pageable pageable) {
        return service.listFactStoreFootfall(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactStoreFootfallResponse> get(@PathVariable Long id) {
        return service.getFactStoreFootfall(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactStoreFootfallResponse create(@Valid @RequestBody FactStoreFootfallRequest request) {
        return service.createFactStoreFootfall(request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.deleteFactStoreFootfall(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
