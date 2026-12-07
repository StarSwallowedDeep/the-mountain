package com.themountain.api.controller;

import com.themountain.api.dto.masterdata.DimCategoryRequest;
import com.themountain.api.dto.masterdata.DimCategoryResponse;
import com.themountain.api.service.ProductMasterDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dim-category")
@RequiredArgsConstructor
public class DimCategoryController {
    private final ProductMasterDataService service;

    @GetMapping
    public Page<DimCategoryResponse> list(Pageable pageable) {
        return service.listCategories(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DimCategoryResponse> get(@PathVariable Long id) {
        return service.getCategory(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<DimCategoryResponse> create(@Valid @RequestBody DimCategoryRequest request) {
        return ResponseEntity.ok(service.createCategory(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DimCategoryResponse> update(@PathVariable Long id,
                                               @Valid @RequestBody DimCategoryRequest request) {
        return ResponseEntity.ok(service.updateCategory(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}
