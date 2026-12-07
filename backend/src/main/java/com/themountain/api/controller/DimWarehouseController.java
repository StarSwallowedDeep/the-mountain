package com.themountain.api.controller;

import com.themountain.api.dto.masterdata.DimWarehouseRequest;
import com.themountain.api.dto.masterdata.DimWarehouseResponse;
import com.themountain.api.service.MasterCodeDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dim-warehouse")
@RequiredArgsConstructor
public class DimWarehouseController {
    private final MasterCodeDataService service;

    @GetMapping
    public Page<DimWarehouseResponse> list(Pageable pageable) {
        return service.listWarehouses(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DimWarehouseResponse> get(@PathVariable String id) {
        return service.getWarehouse(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public DimWarehouseResponse create(@Valid @RequestBody DimWarehouseRequest request) {
        return service.createWarehouse(request);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DimWarehouseResponse> update(@PathVariable String id, @Valid @RequestBody DimWarehouseRequest request) {
        return service.updateWarehouse(id, request).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        return service.deleteWarehouse(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
