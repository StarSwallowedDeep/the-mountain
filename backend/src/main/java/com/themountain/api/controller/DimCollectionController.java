package com.themountain.api.controller;

import com.themountain.api.dto.masterdata.DimCollectionRequest;
import com.themountain.api.dto.masterdata.DimCollectionResponse;
import com.themountain.api.service.ProductCatalogMasterDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dim-collection")
@RequiredArgsConstructor
public class DimCollectionController {
    private final ProductCatalogMasterDataService service;

    @GetMapping
    public Page<DimCollectionResponse> list(Pageable pageable) {
        return service.listCollections(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DimCollectionResponse> get(@PathVariable Long id) {
        return service.getCollection(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public DimCollectionResponse create(@Valid @RequestBody DimCollectionRequest request) {
        return service.createCollection(request);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DimCollectionResponse> update(@PathVariable Long id, @Valid @RequestBody DimCollectionRequest request) {
        return service.updateCollection(id, request).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.deleteCollection(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
