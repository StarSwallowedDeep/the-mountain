package com.themountain.api.controller;

import com.themountain.api.dto.store.FactStoreDailyResponse;
import com.themountain.api.dto.store.FactStoreDailyRequest;
import com.themountain.api.service.StoreOperationsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** 매장 운영 데이터 API. 기존 URL과 등록·조회·삭제 기능을 유지한다. */
@RestController
@RequestMapping("/api/fact-store-daily")
@RequiredArgsConstructor
public class FactStoreDailyController {
    private final StoreOperationsService service;

    @GetMapping
    public Page<FactStoreDailyResponse> list(Pageable pageable) {
        return service.listFactStoreDaily(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactStoreDailyResponse> get(@PathVariable Long id) {
        return service.getFactStoreDaily(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactStoreDailyResponse create(@Valid @RequestBody FactStoreDailyRequest request) {
        return service.createFactStoreDaily(request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.deleteFactStoreDaily(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
