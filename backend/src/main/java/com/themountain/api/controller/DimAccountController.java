package com.themountain.api.controller;

import com.themountain.api.dto.finance.DimAccountRequest;
import com.themountain.api.dto.finance.DimAccountResponse;
import com.themountain.api.service.FinanceMasterDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 도메인: S. 재무/회계
 * 테이블: dim_account
 */
@RestController
@RequestMapping("/api/dim-account")
@RequiredArgsConstructor
public class DimAccountController {

    private final FinanceMasterDataService service;

    @GetMapping
    public Page<DimAccountResponse> list(Pageable pageable) {
        return service.listAccounts(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DimAccountResponse> get(@PathVariable String id) {
        return service.getAccount(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<DimAccountResponse> create(@Valid @RequestBody DimAccountRequest request) {
        return ResponseEntity.ok(service.createAccount(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DimAccountResponse> update(@PathVariable String id,
                                                     @Valid @RequestBody DimAccountRequest request) {
        return ResponseEntity.ok(service.updateAccount(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        service.deleteAccount(id);
        return ResponseEntity.noContent().build();
    }
}
