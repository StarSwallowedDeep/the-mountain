package com.themountain.api.controller;

import com.themountain.api.dto.masterdata.DimCostCenterRequest;
import com.themountain.api.dto.masterdata.DimCostCenterResponse;
import com.themountain.api.service.OrganizationMasterDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dim-cost-center")
@RequiredArgsConstructor
public class DimCostCenterController {
    private final OrganizationMasterDataService service;

    @GetMapping
    public Page<DimCostCenterResponse> list(Pageable pageable) {
        return service.listCostCenters(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DimCostCenterResponse> get(@PathVariable String id) {
        return service.getCostCenter(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public DimCostCenterResponse create(@Valid @RequestBody DimCostCenterRequest request) {
        return service.createCostCenter(request);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DimCostCenterResponse> update(@PathVariable String id, @Valid @RequestBody DimCostCenterRequest request) {
        return service.updateCostCenter(id, request).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        return service.deleteCostCenter(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
