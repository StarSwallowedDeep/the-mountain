package com.themountain.api.controller;

import com.themountain.api.dto.masterdata.DimFactoryRequest;
import com.themountain.api.dto.masterdata.DimFactoryResponse;
import com.themountain.api.service.OrganizationMasterDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dim-factory")
@RequiredArgsConstructor
public class DimFactoryController {
    private final OrganizationMasterDataService service;

    @GetMapping
    public Page<DimFactoryResponse> list(Pageable pageable) {
        return service.listFactories(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DimFactoryResponse> get(@PathVariable Long id) {
        return service.getFactory(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public DimFactoryResponse create(@Valid @RequestBody DimFactoryRequest request) {
        return service.createFactory(request);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DimFactoryResponse> update(@PathVariable Long id, @Valid @RequestBody DimFactoryRequest request) {
        return service.updateFactory(id, request).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.deleteFactory(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
