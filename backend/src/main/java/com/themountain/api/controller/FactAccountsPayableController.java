package com.themountain.api.controller;

import com.themountain.api.controller.support.ControllerResponseSupport;
import com.themountain.api.dto.finance.FactAccountsPayableRequest;
import com.themountain.api.dto.finance.FactAccountsPayableResponse;
import com.themountain.api.service.FactAccountsPayableService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 도메인: S. 재무/회계
 * 테이블: fact_accounts_payable
 */

@RestController
@RequestMapping("/api/fact-accounts-payable")
@RequiredArgsConstructor
public class FactAccountsPayableController {

    private final FactAccountsPayableService service;

    @GetMapping
    public Page<FactAccountsPayableResponse> list(Pageable pageable) {
        return service.list(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactAccountsPayableResponse> get(@PathVariable Long id) {
        return service.get(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactAccountsPayableResponse create(@Valid @RequestBody FactAccountsPayableRequest request) {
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
