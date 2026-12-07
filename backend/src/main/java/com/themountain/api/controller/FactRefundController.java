package com.themountain.api.controller;

import com.themountain.api.dto.order.FactRefundResponse;
import com.themountain.api.service.OrderTransactionDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// 주문 취소(CancelClaimService)·반품(ReturnService) 흐름에서 자동 생성 — 수동 등록·삭제 없음(CODING_GUIDE 2-9-1)
@RestController
@RequestMapping("/api/fact-refund")
@RequiredArgsConstructor
public class FactRefundController {
    private final OrderTransactionDataService service;

    @GetMapping
    public Page<FactRefundResponse> list(Pageable pageable) {
        return service.listRefunds(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactRefundResponse> get(@PathVariable Long id) {
        return service.getRefund(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
