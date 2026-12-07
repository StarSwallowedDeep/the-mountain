package com.themountain.api.controller;

import com.themountain.api.dto.masterdata.DimProductStyleRequest;
import com.themountain.api.dto.masterdata.DimProductStyleResponse;
import com.themountain.api.service.ProductCatalogMasterDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dim-product-style")
@RequiredArgsConstructor
public class DimProductStyleController {
    private final ProductCatalogMasterDataService service;

    @GetMapping
    public Page<DimProductStyleResponse> list(Pageable pageable) { return service.listProductStyles(pageable); }

    @GetMapping("/{id}")
    public ResponseEntity<DimProductStyleResponse> get(@PathVariable String id) {
        return service.getProductStyle(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public DimProductStyleResponse create(@Valid @RequestBody DimProductStyleRequest request) {
        return service.createProductStyle(request);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DimProductStyleResponse> update(@PathVariable String id, @Valid @RequestBody DimProductStyleRequest request) {
        return service.updateProductStyle(id, request).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        return service.deleteProductStyle(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
