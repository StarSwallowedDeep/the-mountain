package com.themountain.api.controller;

import com.themountain.api.dto.masterdata.DimSupplierRequest;
import com.themountain.api.dto.masterdata.DimSupplierResponse;
import com.themountain.api.service.OrganizationMasterDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dim-supplier")
@RequiredArgsConstructor
public class DimSupplierController {
    private final OrganizationMasterDataService service;

    @GetMapping
    public Page<DimSupplierResponse> list(Pageable pageable) {
        return service.listSuppliers(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DimSupplierResponse> get(@PathVariable Long id) {
        return service.getSupplier(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public DimSupplierResponse create(@Valid @RequestBody DimSupplierRequest request) {
        return service.createSupplier(request);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DimSupplierResponse> update(@PathVariable Long id, @Valid @RequestBody DimSupplierRequest request) {
        return service.updateSupplier(id, request).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.deleteSupplier(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
