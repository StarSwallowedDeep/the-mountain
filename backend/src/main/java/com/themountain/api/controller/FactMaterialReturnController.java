package com.themountain.api.controller;

import com.themountain.api.dto.production.FactMaterialReturnRequest;
import com.themountain.api.dto.production.FactMaterialReturnResponse;
import com.themountain.api.service.ProductionDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fact-material-return")
@RequiredArgsConstructor
public class FactMaterialReturnController {
    private final ProductionDataService service;

    @GetMapping
    public Page<FactMaterialReturnResponse> list(Pageable pageable) {
        return service.listMaterialReturns(pageable);
    }
    @GetMapping("/{id}")
    public ResponseEntity<FactMaterialReturnResponse> get(@PathVariable Long id) {
        return service.getMaterialReturn(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    @PostMapping
    public FactMaterialReturnResponse create(@Valid @RequestBody FactMaterialReturnRequest request) {
        return service.createMaterialReturn(request);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.deleteMaterialReturn(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
