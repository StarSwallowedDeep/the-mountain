package com.themountain.api.controller;

import com.themountain.api.dto.order.FactOrderCancelResponse;
import com.themountain.api.service.OrderTransactionDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// 주문 취소 흐름(CancelClaimService)에서 자동 생성 — 수동 등록·삭제 없음(CODING_GUIDE 2-9-1)
@RestController
@RequestMapping("/api/fact-order-cancel")
@RequiredArgsConstructor
public class FactOrderCancelController {
    private final OrderTransactionDataService service;

    @GetMapping
    public Page<FactOrderCancelResponse> list(Pageable pageable) {
        return service.listCancels(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactOrderCancelResponse> get(@PathVariable Long id) {
        return service.getCancel(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
