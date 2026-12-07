package com.themountain.api.controller;

import com.themountain.api.dto.order.FactPaymentResponse;
import com.themountain.api.service.OrderTransactionDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// 주문 시 자동 생성되고 주문 취소 시 상태가 '취소'로 바뀜 — 수동 등록·삭제 없음(CODING_GUIDE 2-9-1)
@RestController
@RequestMapping("/api/fact-payment")
@RequiredArgsConstructor
public class FactPaymentController {
    private final OrderTransactionDataService service;

    @GetMapping
    public Page<FactPaymentResponse> list(Pageable pageable) {
        return service.listPayments(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactPaymentResponse> get(@PathVariable Long id) {
        return service.getPayment(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
