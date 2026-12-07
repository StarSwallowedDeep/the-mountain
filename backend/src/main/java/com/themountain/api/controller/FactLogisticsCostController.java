package com.themountain.api.controller;

import com.themountain.api.dto.inventory.FactLogisticsCostRequest;
import com.themountain.api.dto.inventory.FactLogisticsCostResponse;
import com.themountain.api.service.InventoryTransactionDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fact-logistics-cost")
@RequiredArgsConstructor
public class FactLogisticsCostController {
    private final InventoryTransactionDataService service;

    @GetMapping
    public Page<FactLogisticsCostResponse> list(Pageable pageable) {
        return service.listLogisticsCosts(pageable);
    }
    @GetMapping("/{id}")
    public ResponseEntity<FactLogisticsCostResponse> get(@PathVariable Long id) {
        return service.getLogisticsCost(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    @PostMapping
    public FactLogisticsCostResponse create(@Valid @RequestBody FactLogisticsCostRequest request) {
        return service.createLogisticsCost(request);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.deleteLogisticsCost(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
