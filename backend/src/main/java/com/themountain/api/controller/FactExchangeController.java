package com.themountain.api.controller;

import com.themountain.api.dto.order.FactExchangeResponse;
import com.themountain.api.service.FactExchangeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 도메인: N. 주문/결제/환불/반품/교환
 * 테이블: fact_exchange
 */

@RestController
@RequestMapping("/api/fact-exchange")
@RequiredArgsConstructor
public class FactExchangeController {

    private final FactExchangeService service;

    @GetMapping
    public Page<FactExchangeResponse> list(Pageable pageable) {
        return service.list(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactExchangeResponse> get(@PathVariable Long id) {
        return service.get(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

}
