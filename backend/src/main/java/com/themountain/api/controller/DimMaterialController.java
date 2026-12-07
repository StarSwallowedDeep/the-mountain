package com.themountain.api.controller;

import com.themountain.api.dto.masterdata.DimMaterialRequest;
import com.themountain.api.dto.masterdata.DimMaterialResponse;
import com.themountain.api.service.ProductCatalogMasterDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dim-material")
@RequiredArgsConstructor
public class DimMaterialController {
    private final ProductCatalogMasterDataService service;

    @GetMapping
    public Page<DimMaterialResponse> list(Pageable pageable) {
        return service.listMaterials(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DimMaterialResponse> get(@PathVariable Long id) {
        return service.getMaterial(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public DimMaterialResponse create(@Valid @RequestBody DimMaterialRequest request) {
        return service.createMaterial(request);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DimMaterialResponse> update(@PathVariable Long id, @Valid @RequestBody DimMaterialRequest request) {
        return service.updateMaterial(id, request).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.deleteMaterial(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
