package com.themountain.api.controller;

import com.themountain.api.dto.procurement.FactPurchaseInvoiceRequest;
import com.themountain.api.dto.procurement.FactPurchaseInvoiceResponse;
import com.themountain.api.service.ProcurementDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fact-purchase-invoice")
@RequiredArgsConstructor
public class FactPurchaseInvoiceController {
    private final ProcurementDataService service;

    @GetMapping
    public Page<FactPurchaseInvoiceResponse> list(Pageable pageable) {
        return service.listPurchaseInvoices(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactPurchaseInvoiceResponse> get(@PathVariable String id) {
        return service.getPurchaseInvoice(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactPurchaseInvoiceResponse create(@Valid @RequestBody FactPurchaseInvoiceRequest request) {
        return service.createPurchaseInvoice(request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        return service.deletePurchaseInvoice(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
