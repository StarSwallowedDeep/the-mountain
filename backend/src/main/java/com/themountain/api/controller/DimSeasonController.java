package com.themountain.api.controller;

import com.themountain.api.dto.masterdata.DimSeasonRequest;
import com.themountain.api.dto.masterdata.DimSeasonResponse;
import com.themountain.api.service.ProductMasterDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dim-season")
@RequiredArgsConstructor
public class DimSeasonController {
    private final ProductMasterDataService service;

    @GetMapping
    public Page<DimSeasonResponse> list(Pageable pageable) {
        return service.listSeasons(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DimSeasonResponse> get(@PathVariable String id) {
        return service.getSeason(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<DimSeasonResponse> create(@Valid @RequestBody DimSeasonRequest request) {
        return ResponseEntity.ok(service.createSeason(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DimSeasonResponse> update(@PathVariable String id,
                                             @Valid @RequestBody DimSeasonRequest request) {
        return ResponseEntity.ok(service.updateSeason(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        service.deleteSeason(id);
        return ResponseEntity.noContent().build();
    }
}
