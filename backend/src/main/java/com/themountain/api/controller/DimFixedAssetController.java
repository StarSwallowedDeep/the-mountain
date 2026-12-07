package com.themountain.api.controller;

import com.themountain.api.dto.masterdata.DimFixedAssetRequest;
import com.themountain.api.dto.masterdata.DimFixedAssetResponse;
import com.themountain.api.service.OrganizationMasterDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dim-fixed-asset")
@RequiredArgsConstructor
public class DimFixedAssetController {
    private final OrganizationMasterDataService service;

    @GetMapping
    public Page<DimFixedAssetResponse> list(Pageable pageable) {
        return service.listFixedAssets(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DimFixedAssetResponse> get(@PathVariable String id) {
        return service.getFixedAsset(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public DimFixedAssetResponse create(@Valid @RequestBody DimFixedAssetRequest request) {
        return service.createFixedAsset(request);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DimFixedAssetResponse> update(@PathVariable String id, @Valid @RequestBody DimFixedAssetRequest request) {
        return service.updateFixedAsset(id, request).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        return service.deleteFixedAsset(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
