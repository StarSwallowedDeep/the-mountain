package com.themountain.api.controller;

import com.themountain.api.dto.production.FactProductionOrderRequest;
import com.themountain.api.dto.production.FactProductionOrderResponse;
import com.themountain.api.service.ProductionDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fact-production-order")
@RequiredArgsConstructor
public class FactProductionOrderController {
    private final ProductionDataService service;

    @GetMapping
    public Page<FactProductionOrderResponse> list(Pageable pageable) {
        return service.listOrders(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactProductionOrderResponse> get(@PathVariable String id) {
        return service.getOrder(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactProductionOrderResponse create(@Valid @RequestBody FactProductionOrderRequest request) {
        return service.createOrder(request);
    }

    // 지시·진행중 → 취소 (완료된 LOT 가 있으면 불가)
    @PostMapping("/{id}/cancel")
    public FactProductionOrderResponse cancel(@PathVariable String id) {
        return service.cancelOrder(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        return service.deleteOrder(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
