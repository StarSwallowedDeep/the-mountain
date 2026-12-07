package com.themountain.api.controller;

import com.themountain.api.dto.production.FactProductionDefectRequest;
import com.themountain.api.dto.production.FactProductionDefectResponse;
import com.themountain.api.service.ProductionDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fact-production-defect")
@RequiredArgsConstructor
public class FactProductionDefectController {
    private final ProductionDataService service;

    @GetMapping
    public Page<FactProductionDefectResponse> list(Pageable pageable) {
        return service.listDefects(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactProductionDefectResponse> get(@PathVariable Long id) {
        return service.getDefect(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactProductionDefectResponse create(@Valid @RequestBody FactProductionDefectRequest request) {
        return service.createDefect(request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.deleteDefect(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
