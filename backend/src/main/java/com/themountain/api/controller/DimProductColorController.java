package com.themountain.api.controller;

import com.themountain.api.dto.masterdata.DimProductColorRequest;
import com.themountain.api.dto.masterdata.DimProductColorResponse;
import com.themountain.api.service.ProductMasterDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dim-product-color")
@RequiredArgsConstructor
public class DimProductColorController {
    private final ProductMasterDataService service;

    @GetMapping
    public Page<DimProductColorResponse> list(Pageable pageable) {
        return service.listColors(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DimProductColorResponse> get(@PathVariable Long id) {
        return service.getColor(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<DimProductColorResponse> create(@Valid @RequestBody DimProductColorRequest request) {
        return ResponseEntity.ok(service.createColor(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DimProductColorResponse> update(@PathVariable Long id,
                                                   @Valid @RequestBody DimProductColorRequest request) {
        return ResponseEntity.ok(service.updateColor(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteColor(id);
        return ResponseEntity.noContent().build();
    }
}
