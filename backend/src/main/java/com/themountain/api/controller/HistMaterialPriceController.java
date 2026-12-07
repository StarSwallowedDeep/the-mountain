package com.themountain.api.controller;

import com.themountain.api.controller.support.ControllerResponseSupport;
import com.themountain.api.dto.history.HistMaterialPriceRequest;
import com.themountain.api.dto.history.HistMaterialPriceResponse;
import com.themountain.api.service.HistMaterialPriceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 도메인: D. 상품기획 / MD / 원가
 * 테이블: hist_material_price
 */

@RestController
@RequestMapping("/api/hist-material-price")
@RequiredArgsConstructor
public class HistMaterialPriceController {

    private final HistMaterialPriceService service;

    @GetMapping
    public Page<HistMaterialPriceResponse> list(Pageable pageable) {
        return service.list(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<HistMaterialPriceResponse> get(@PathVariable Long id) {
        return service.get(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public HistMaterialPriceResponse create(@Valid @RequestBody HistMaterialPriceRequest request) {
        return service.create(request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return ControllerResponseSupport.deleteIfExists(
                () -> service.existsById(id),
                () -> service.deleteById(id)
        );
    }

}
