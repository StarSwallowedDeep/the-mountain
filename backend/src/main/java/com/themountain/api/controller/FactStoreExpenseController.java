package com.themountain.api.controller;

import com.themountain.api.dto.store.FactStoreExpenseResponse;
import com.themountain.api.dto.store.FactStoreExpenseRequest;
import com.themountain.api.service.StoreOperationsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** 매장 운영 데이터 API. 기존 URL과 등록·조회·삭제 기능을 유지한다. */
@RestController
@RequestMapping("/api/fact-store-expense")
@RequiredArgsConstructor
public class FactStoreExpenseController {
    private final StoreOperationsService service;

    @GetMapping
    public Page<FactStoreExpenseResponse> list(Pageable pageable) {
        return service.listFactStoreExpense(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactStoreExpenseResponse> get(@PathVariable Long id) {
        return service.getFactStoreExpense(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactStoreExpenseResponse create(@Valid @RequestBody FactStoreExpenseRequest request) {
        return service.createFactStoreExpense(request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.deleteFactStoreExpense(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
