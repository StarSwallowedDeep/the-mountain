package com.themountain.api.controller;

import com.themountain.api.dto.hr.FactBenefitRequest;
import com.themountain.api.dto.hr.FactBenefitResponse;
import com.themountain.api.service.HrDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** FactBenefit API. Controller는 HTTP 요청/응답만 담당한다. */
@RestController
@RequestMapping("/api/fact-benefit")
@RequiredArgsConstructor
public class FactBenefitController {
    private final HrDataService service;

    @GetMapping
    public Page<FactBenefitResponse> list(Pageable pageable) {
        return service.listBenefits(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactBenefitResponse> get(@PathVariable Long id) {
        return service.getBenefit(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactBenefitResponse create(@Valid @RequestBody FactBenefitRequest request) {
        return service.createBenefit(request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!service.deleteBenefit(id)) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }
}
