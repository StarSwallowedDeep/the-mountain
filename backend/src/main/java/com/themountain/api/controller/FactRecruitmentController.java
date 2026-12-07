package com.themountain.api.controller;

import com.themountain.api.dto.hr.FactRecruitmentRequest;
import com.themountain.api.dto.hr.FactRecruitmentResponse;
import com.themountain.api.service.HrDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** FactRecruitment API. Controller는 HTTP 요청/응답만 담당한다. */
@RestController
@RequestMapping("/api/fact-recruitment")
@RequiredArgsConstructor
public class FactRecruitmentController {
    private final HrDataService service;

    @GetMapping
    public Page<FactRecruitmentResponse> list(Pageable pageable) {
        return service.listRecruitments(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactRecruitmentResponse> get(@PathVariable Long id) {
        return service.getRecruitment(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactRecruitmentResponse create(@Valid @RequestBody FactRecruitmentRequest request) {
        return service.createRecruitment(request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!service.deleteRecruitment(id)) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }
}
