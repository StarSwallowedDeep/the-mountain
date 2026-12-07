package com.themountain.api.controller;

import com.themountain.api.dto.hr.FactOvertimeRequest;
import com.themountain.api.dto.hr.FactOvertimeResponse;
import com.themountain.api.service.HrDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** FactOvertime API. Controller는 HTTP 요청/응답만 담당한다. */
@RestController
@RequestMapping("/api/fact-overtime")
@RequiredArgsConstructor
public class FactOvertimeController {
    private final HrDataService service;

    @GetMapping
    public Page<FactOvertimeResponse> list(Pageable pageable) {
        return service.listOvertime(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactOvertimeResponse> get(@PathVariable Long id) {
        return service.getOvertime(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactOvertimeResponse create(@Valid @RequestBody FactOvertimeRequest request) {
        return service.createOvertime(request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!service.deleteOvertime(id)) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }
}
