package com.themountain.api.controller;

import com.themountain.api.controller.support.ControllerResponseSupport;
import com.themountain.api.dto.finance.FactSettlementRequest;
import com.themountain.api.dto.finance.FactSettlementResponse;
import com.themountain.api.service.FactSettlementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 도메인: F. 채널 / 판매 / 정산
 * 테이블: fact_settlement
 */

@RestController
@RequestMapping("/api/fact-settlement")
@RequiredArgsConstructor
public class FactSettlementController {

    private final FactSettlementService service;

    @GetMapping
    public Page<FactSettlementResponse> list(Pageable pageable) {
        return service.list(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactSettlementResponse> get(@PathVariable Long id) {
        return service.get(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactSettlementResponse create(@Valid @RequestBody FactSettlementRequest request) {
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
