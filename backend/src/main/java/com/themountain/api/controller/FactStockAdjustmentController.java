package com.themountain.api.controller;

import com.themountain.api.dto.inventory.FactStockAdjustmentRequest;
import com.themountain.api.dto.inventory.FactStockAdjustmentResponse;
import com.themountain.api.service.StockAdjustmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// 재고 실사 보정: 등록만 있고 수정·삭제는 없다. 정정은 새 보정으로 한다(원장은 고치지 않는 기록).
@RestController
@RequestMapping("/api/fact-stock-adjustment")
@RequiredArgsConstructor
public class FactStockAdjustmentController {
    private final StockAdjustmentService service;

    @GetMapping
    public Page<FactStockAdjustmentResponse> list(Pageable pageable) {
        return service.list(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactStockAdjustmentResponse> get(@PathVariable Long id) {
        return service.get(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactStockAdjustmentResponse create(@Valid @RequestBody FactStockAdjustmentRequest request) {
        return service.create(request);
    }
}
