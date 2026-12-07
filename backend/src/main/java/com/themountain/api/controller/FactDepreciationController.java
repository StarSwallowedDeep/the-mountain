package com.themountain.api.controller;

import com.themountain.api.controller.support.ControllerResponseSupport;
import com.themountain.api.dto.finance.FactDepreciationRequest;
import com.themountain.api.dto.finance.FactDepreciationResponse;
import com.themountain.api.service.FactDepreciationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 도메인: S. 재무/회계
 * 테이블: fact_depreciation
 */

@RestController
@RequestMapping("/api/fact-depreciation")
@RequiredArgsConstructor
public class FactDepreciationController {

    private final FactDepreciationService service;

    @GetMapping
    public Page<FactDepreciationResponse> list(Pageable pageable) {
        return service.list(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactDepreciationResponse> get(@PathVariable Long id) {
        return service.get(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactDepreciationResponse create(@Valid @RequestBody FactDepreciationRequest request) {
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
