package com.themountain.api.controller;

import com.themountain.api.dto.order.FactOrderCancelItemResponse;
import com.themountain.api.service.OrderTransactionDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// 주문 취소 흐름(CancelClaimService)에서 자동 생성 — 수동 등록·삭제 없음(CODING_GUIDE 2-9-1)
@RestController
@RequestMapping("/api/fact-order-cancel-item")
@RequiredArgsConstructor
public class FactOrderCancelItemController {
    private final OrderTransactionDataService service;

    @GetMapping
    public Page<FactOrderCancelItemResponse> list(Pageable pageable) {
        return service.listCancelItems(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactOrderCancelItemResponse> get(@PathVariable Long id) {
        return service.getCancelItem(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
