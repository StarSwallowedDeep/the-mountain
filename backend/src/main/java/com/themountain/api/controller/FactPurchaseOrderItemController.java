package com.themountain.api.controller;

import com.themountain.api.dto.procurement.FactPurchaseOrderItemRequest;
import com.themountain.api.dto.procurement.FactPurchaseOrderItemResponse;
import com.themountain.api.service.ProcurementDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fact-purchase-order-item")
@RequiredArgsConstructor
public class FactPurchaseOrderItemController {
    private final ProcurementDataService service;

    @GetMapping
    public Page<FactPurchaseOrderItemResponse> list(Pageable pageable) {
        return service.listPurchaseOrderItems(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactPurchaseOrderItemResponse> get(@PathVariable Long id) {
        return service.getPurchaseOrderItem(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactPurchaseOrderItemResponse create(@Valid @RequestBody FactPurchaseOrderItemRequest request) {
        return service.createPurchaseOrderItem(request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.deletePurchaseOrderItem(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
