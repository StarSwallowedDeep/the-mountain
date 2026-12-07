package com.themountain.api.controller;

import com.themountain.api.dto.masterdata.DimBrandRequest;
import com.themountain.api.dto.masterdata.DimBrandResponse;
import com.themountain.api.service.ProductCatalogMasterDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dim-brand")
@RequiredArgsConstructor
public class DimBrandController {
    private final ProductCatalogMasterDataService service;

    @GetMapping
    public Page<DimBrandResponse> list(Pageable pageable) {
        return service.listBrands(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DimBrandResponse> get(@PathVariable Long id) {
        return service.getBrand(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public DimBrandResponse create(@Valid @RequestBody DimBrandRequest request) {
        return service.createBrand(request);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DimBrandResponse> update(@PathVariable Long id, @Valid @RequestBody DimBrandRequest request) {
        return service.updateBrand(id, request).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.deleteBrand(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
