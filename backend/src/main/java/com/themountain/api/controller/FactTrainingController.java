package com.themountain.api.controller;

import com.themountain.api.dto.hr.FactTrainingRequest;
import com.themountain.api.dto.hr.FactTrainingResponse;
import com.themountain.api.service.HrDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** FactTraining API. Controller는 HTTP 요청/응답만 담당한다. */
@RestController
@RequestMapping("/api/fact-training")
@RequiredArgsConstructor
public class FactTrainingController {
    private final HrDataService service;

    @GetMapping
    public Page<FactTrainingResponse> list(Pageable pageable) {
        return service.listTraining(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactTrainingResponse> get(@PathVariable Long id) {
        return service.getTraining(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactTrainingResponse create(@Valid @RequestBody FactTrainingRequest request) {
        return service.createTraining(request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!service.deleteTraining(id)) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }
}
