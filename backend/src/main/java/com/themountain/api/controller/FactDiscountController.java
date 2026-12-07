package com.themountain.api.controller;

import com.themountain.api.dto.order.FactDiscountResponse;
import com.themountain.api.service.OrderTransactionDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// 주문 시 쿠폰·포인트·등급 할인이 자동 기록됨 — 수동 등록·삭제 없음(CODING_GUIDE 2-9-1)
@RestController
@RequestMapping("/api/fact-discount")
@RequiredArgsConstructor
public class FactDiscountController {
    private final OrderTransactionDataService service;

    @GetMapping
    public Page<FactDiscountResponse> list(Pageable pageable) {
        return service.listDiscounts(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactDiscountResponse> get(@PathVariable Long id) {
        return service.getDiscount(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
