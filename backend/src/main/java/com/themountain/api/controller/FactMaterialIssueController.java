package com.themountain.api.controller;

import com.themountain.api.dto.production.FactMaterialIssueRequest;
import com.themountain.api.dto.production.FactMaterialIssueResponse;
import com.themountain.api.service.ProductionDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fact-material-issue")
@RequiredArgsConstructor
public class FactMaterialIssueController {
    private final ProductionDataService service;

    @GetMapping
    public Page<FactMaterialIssueResponse> list(Pageable pageable) {
        return service.listMaterialIssues(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactMaterialIssueResponse> get(@PathVariable Long id) {
        return service.getMaterialIssue(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactMaterialIssueResponse create(@Valid @RequestBody FactMaterialIssueRequest request) {
        return service.createMaterialIssue(request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.deleteMaterialIssue(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
