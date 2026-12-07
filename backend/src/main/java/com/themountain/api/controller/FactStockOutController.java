package com.themountain.api.controller;

import com.themountain.api.dto.inventory.FactStockOutRequest;
import com.themountain.api.dto.inventory.FactStockOutResponse;
import com.themountain.api.service.InventoryTransactionDataService;
import com.themountain.api.service.StockOutService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// 채널 출고·교환 출고는 배송 스케줄러·교환이 자동 생성한다. 매장 출고·폐기 출고만 수동으로 등록·삭제한다(CODING_GUIDE 2-9-1).
@RestController
@RequestMapping("/api/fact-stock-out")
@RequiredArgsConstructor
public class FactStockOutController {
    private final InventoryTransactionDataService service;
    private final StockOutService stockOutService;

    @GetMapping
    public Page<FactStockOutResponse> list(Pageable pageable) {
        return service.listStockOuts(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactStockOutResponse> get(@PathVariable Long id) {
        return service.getStockOut(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactStockOutResponse create(@Valid @RequestBody FactStockOutRequest request) {
        return stockOutService.create(request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        stockOutService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
