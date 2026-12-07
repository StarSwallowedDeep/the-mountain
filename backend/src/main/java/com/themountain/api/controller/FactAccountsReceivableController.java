package com.themountain.api.controller;

import com.themountain.api.controller.support.ControllerResponseSupport;
import com.themountain.api.dto.finance.FactAccountsReceivableCollectRequest;
import com.themountain.api.dto.finance.FactAccountsReceivableRequest;
import com.themountain.api.dto.finance.FactAccountsReceivableResponse;
import com.themountain.api.service.FactAccountsReceivableService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 도메인: S. 재무/회계
 * 테이블: fact_accounts_receivable
 */

@RestController
@RequestMapping("/api/fact-accounts-receivable")
@RequiredArgsConstructor
public class FactAccountsReceivableController {

    private final FactAccountsReceivableService service;

    @GetMapping
    public Page<FactAccountsReceivableResponse> list(Pageable pageable) {
        return service.list(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactAccountsReceivableResponse> get(@PathVariable Long id) {
        return service.get(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactAccountsReceivableResponse create(@Valid @RequestBody FactAccountsReceivableRequest request) {
        return service.create(request);
    }

    // 회수 등록: 이번에 회수한 금액을 누적한다. 누적이 청구금액에 이르면 회수완료가 된다.
    @PostMapping("/{id}/collect")
    public FactAccountsReceivableResponse collect(@PathVariable Long id, @Valid @RequestBody FactAccountsReceivableCollectRequest request) {
        return service.collect(id, request.getAmount());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return ControllerResponseSupport.deleteIfExists(
                () -> service.existsById(id),
                () -> service.deleteById(id)
        );
    }

}
