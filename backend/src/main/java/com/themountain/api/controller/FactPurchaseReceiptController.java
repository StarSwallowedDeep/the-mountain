package com.themountain.api.controller;

import com.themountain.api.dto.procurement.FactPurchaseReceiptRequest;
import com.themountain.api.dto.procurement.FactPurchaseReceiptResponse;
import com.themountain.api.service.ProcurementDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fact-purchase-receipt")
@RequiredArgsConstructor
public class FactPurchaseReceiptController {
    private final ProcurementDataService service;

    @GetMapping
    public Page<FactPurchaseReceiptResponse> list(Pageable pageable) {
        return service.listPurchaseReceipts(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactPurchaseReceiptResponse> get(@PathVariable Long id) {
        return service.getPurchaseReceipt(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactPurchaseReceiptResponse create(@Valid @RequestBody FactPurchaseReceiptRequest request) {
        return service.createPurchaseReceipt(request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.deletePurchaseReceipt(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
