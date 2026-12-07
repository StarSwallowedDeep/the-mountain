package com.themountain.api.controller;

import com.themountain.api.dto.inventory.FactStockInRequest;
import com.themountain.api.dto.inventory.FactStockInResponse;
import com.themountain.api.service.InventoryTransactionDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fact-stock-in")
@RequiredArgsConstructor
public class FactStockInController {
    private final InventoryTransactionDataService service;

    @GetMapping
    public Page<FactStockInResponse> list(Pageable pageable) {
        return service.listStockIns(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactStockInResponse> get(@PathVariable Long id) {
        return service.getStockIn(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    /** 입고 등록과 재고 원장 반영은 기존 StockInService의 단일 트랜잭션을 사용한다. */
    @PostMapping
    public ResponseEntity<FactStockInResponse> create(@Valid @RequestBody FactStockInRequest request) {
        return ResponseEntity.ok(service.createStockIn(request));
    }

    /** 삭제 시 재고 원장에 반대 부호 조정 행을 기록하는 기존 로직을 유지한다. 없으면 404, 출고된 수량이 있으면 400. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteStockIn(id);
        return ResponseEntity.noContent().build();
    }
}
