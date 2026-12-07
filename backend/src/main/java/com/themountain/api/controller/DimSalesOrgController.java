package com.themountain.api.controller;

import com.themountain.api.dto.masterdata.DimSalesOrgRequest;
import com.themountain.api.dto.masterdata.DimSalesOrgResponse;
import com.themountain.api.service.OrganizationMasterDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dim-sales-org")
@RequiredArgsConstructor
public class DimSalesOrgController {
    private final OrganizationMasterDataService service;

    @GetMapping
    public Page<DimSalesOrgResponse> list(Pageable pageable) {
        return service.listSalesOrgs(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DimSalesOrgResponse> get(@PathVariable Long id) {
        return service.getSalesOrg(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public DimSalesOrgResponse create(@Valid @RequestBody DimSalesOrgRequest request) {
        return service.createSalesOrg(request);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DimSalesOrgResponse> update(@PathVariable Long id, @Valid @RequestBody DimSalesOrgRequest request) {
        return service.updateSalesOrg(id, request).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.deleteSalesOrg(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
