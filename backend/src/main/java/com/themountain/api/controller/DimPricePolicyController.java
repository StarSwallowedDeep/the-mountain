package com.themountain.api.controller;

import com.themountain.api.dto.masterdata.DimPricePolicyRequest;
import com.themountain.api.dto.masterdata.DimPricePolicyResponse;
import com.themountain.api.service.MasterCodeDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dim-price-policy")
@RequiredArgsConstructor
public class DimPricePolicyController {
    private final MasterCodeDataService service;

    @GetMapping
    public Page<DimPricePolicyResponse> list(Pageable pageable) {
        return service.listPricePolicies(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DimPricePolicyResponse> get(@PathVariable Long id) {
        return service.getPricePolicy(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public DimPricePolicyResponse create(@Valid @RequestBody DimPricePolicyRequest request) {
        return service.createPricePolicy(request);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DimPricePolicyResponse> update(@PathVariable Long id, @Valid @RequestBody DimPricePolicyRequest request) {
        return service.updatePricePolicy(id, request).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.deletePricePolicy(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
