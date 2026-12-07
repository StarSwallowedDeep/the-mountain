package com.themountain.api.controller;

import com.themountain.api.controller.support.ControllerResponseSupport;
import com.themountain.api.dto.finance.FactExpenseRequest;
import com.themountain.api.dto.finance.FactExpenseResponse;
import com.themountain.api.service.FactExpenseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 도메인: S. 재무/회계
 * 테이블: fact_expense
 */

@RestController
@RequestMapping("/api/fact-expense")
@RequiredArgsConstructor
public class FactExpenseController {

    private final FactExpenseService service;

    @GetMapping
    public Page<FactExpenseResponse> list(Pageable pageable) {
        return service.list(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactExpenseResponse> get(@PathVariable Long id) {
        return service.get(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactExpenseResponse create(@Valid @RequestBody FactExpenseRequest request) {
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
