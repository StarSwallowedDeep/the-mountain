package com.themountain.api.controller;

import com.themountain.api.dto.procurement.HistSupplierPriceRequest;
import com.themountain.api.dto.procurement.HistSupplierPriceResponse;
import com.themountain.api.service.ProcurementDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/hist-supplier-price")
@RequiredArgsConstructor
public class HistSupplierPriceController {
    private final ProcurementDataService service;

    @GetMapping
    public Page<HistSupplierPriceResponse> list(Pageable pageable) {
        return service.listSupplierPrices(pageable);
    }
    @GetMapping("/{id}")
    public ResponseEntity<HistSupplierPriceResponse> get(@PathVariable Long id) {
        return service.getSupplierPrice(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    @PostMapping
    public HistSupplierPriceResponse create(@Valid @RequestBody HistSupplierPriceRequest request) {
        return service.createSupplierPrice(request);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.deleteSupplierPrice(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
