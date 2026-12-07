package com.themountain.api.controller;

import com.themountain.api.dto.hr.FactPerformanceEvaluationRequest;
import com.themountain.api.dto.hr.FactPerformanceEvaluationResponse;
import com.themountain.api.service.HrDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** FactPerformanceEvaluation API. Controller는 HTTP 요청/응답만 담당한다. */
@RestController
@RequestMapping("/api/fact-performance-evaluation")
@RequiredArgsConstructor
public class FactPerformanceEvaluationController {
    private final HrDataService service;

    @GetMapping
    public Page<FactPerformanceEvaluationResponse> list(Pageable pageable) {
        return service.listEvaluations(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactPerformanceEvaluationResponse> get(@PathVariable Long id) {
        return service.getEvaluation(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactPerformanceEvaluationResponse create(@Valid @RequestBody FactPerformanceEvaluationRequest request) {
        return service.createEvaluation(request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!service.deleteEvaluation(id)) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }
}
