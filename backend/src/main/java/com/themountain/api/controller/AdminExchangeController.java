package com.themountain.api.controller;


import com.themountain.api.dto.claim.AdminExchangeResponse;
import com.themountain.api.dto.claim.ClaimInspectionRequest;
import com.themountain.api.service.ExchangeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@RestController
@RequestMapping("/api/admin/exchanges")
@RequiredArgsConstructor
public class AdminExchangeController {
    private final ExchangeService exchangeService;

    @GetMapping
    public Page<AdminExchangeResponse> list(Pageable pageable) {
        return exchangeService.listExchanges(pageable);
    }

    @PutMapping("/{exchangeId}/inspection")
    public ResponseEntity<?> completeInspection(@PathVariable Long exchangeId, @Valid @RequestBody ClaimInspectionRequest request) {
        return ResponseEntity.ok(exchangeService.completeInspection(exchangeId, request.getCondition()));
    }

}
