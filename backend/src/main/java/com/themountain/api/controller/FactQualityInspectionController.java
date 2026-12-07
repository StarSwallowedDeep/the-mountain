package com.themountain.api.controller;

import com.themountain.api.controller.support.ControllerResponseSupport;
import com.themountain.api.dto.production.FactQualityInspectionRequest;
import com.themountain.api.dto.production.FactQualityInspectionResponse;
import com.themountain.api.service.FactQualityInspectionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 도메인: L. 생산 프로세스 확장
 * 테이블: fact_quality_inspection
 */

@RestController
@RequestMapping("/api/fact-quality-inspection")
@RequiredArgsConstructor
public class FactQualityInspectionController {

    private final FactQualityInspectionService service;

    @GetMapping
    public Page<FactQualityInspectionResponse> list(Pageable pageable) {
        return service.list(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactQualityInspectionResponse> get(@PathVariable Long id) {
        return service.get(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactQualityInspectionResponse create(@Valid @RequestBody FactQualityInspectionRequest request) {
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
