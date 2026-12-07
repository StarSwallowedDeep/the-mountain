package com.themountain.api.controller;

import com.themountain.api.dto.procurement.FactPurchaseOrderRequest;
import com.themountain.api.dto.procurement.FactPurchaseOrderResponse;
import com.themountain.api.service.ProcurementDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fact-purchase-order")
@RequiredArgsConstructor
public class FactPurchaseOrderController {
    private final ProcurementDataService service;

    @GetMapping
    public Page<FactPurchaseOrderResponse> list(Pageable pageable) {
        return service.listPurchaseOrders(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactPurchaseOrderResponse> get(@PathVariable String id) {
        return service.getPurchaseOrder(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactPurchaseOrderResponse create(@Valid @RequestBody FactPurchaseOrderRequest request) {
        return service.createPurchaseOrder(request);
    }

    // 발주 → 확정
    @PostMapping("/{id}/confirm")
    public FactPurchaseOrderResponse confirm(@PathVariable String id) {
        return service.confirmPurchaseOrder(id);
    }

    // 발주·확정 → 취소
    @PostMapping("/{id}/cancel")
    public FactPurchaseOrderResponse cancel(@PathVariable String id) {
        return service.cancelPurchaseOrder(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        return service.deletePurchaseOrder(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
