package com.themountain.api.controller;

import com.themountain.api.dto.inventory.FactDeliveryExceptionRequest;
import com.themountain.api.dto.inventory.FactDeliveryExceptionResponse;
import com.themountain.api.service.InventoryTransactionDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fact-delivery-exception")
@RequiredArgsConstructor
public class FactDeliveryExceptionController {
    private final InventoryTransactionDataService service;

    @GetMapping
    public Page<FactDeliveryExceptionResponse> list(Pageable pageable) {
        return service.listDeliveryExceptions(pageable);
    }
    @GetMapping("/{id}")
    public ResponseEntity<FactDeliveryExceptionResponse> get(@PathVariable Long id) {
        return service.getDeliveryException(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    @PostMapping
    public FactDeliveryExceptionResponse create(@Valid @RequestBody FactDeliveryExceptionRequest request) {
        return service.createDeliveryException(request);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.deleteDeliveryException(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
