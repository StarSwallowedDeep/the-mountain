package com.themountain.api.controller;

import com.themountain.api.dto.procurement.FactSupplierPaymentRequest;
import com.themountain.api.dto.procurement.FactSupplierPaymentResponse;
import com.themountain.api.service.ProcurementDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fact-supplier-payment")
@RequiredArgsConstructor
public class FactSupplierPaymentController {
    private final ProcurementDataService service;

    @GetMapping
    public Page<FactSupplierPaymentResponse> list(Pageable pageable) {
        return service.listSupplierPayments(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactSupplierPaymentResponse> get(@PathVariable Long id) {
        return service.getSupplierPayment(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactSupplierPaymentResponse create(@Valid @RequestBody FactSupplierPaymentRequest request) {
        return service.createSupplierPayment(request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.deleteSupplierPayment(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
