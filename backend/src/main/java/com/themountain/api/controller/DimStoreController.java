package com.themountain.api.controller;

import com.themountain.api.dto.masterdata.DimStoreRequest;
import com.themountain.api.dto.masterdata.DimStoreResponse;
import com.themountain.api.service.OrganizationMasterDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dim-store")
@RequiredArgsConstructor
public class DimStoreController {
    private final OrganizationMasterDataService service;

    @GetMapping
    public Page<DimStoreResponse> list(Pageable pageable) {
        return service.listStores(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DimStoreResponse> get(@PathVariable Long id) {
        return service.getStore(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public DimStoreResponse create(@Valid @RequestBody DimStoreRequest request) {
        return service.createStore(request);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DimStoreResponse> update(@PathVariable Long id, @Valid @RequestBody DimStoreRequest request) {
        return service.updateStore(id, request).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.deleteStore(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
