package com.themountain.api.controller;

import com.themountain.api.dto.inventory.FactInventoryTransactionResponse;
import com.themountain.api.service.InventoryTransactionDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// 조회 전용: 입고·출고·이동은 입고·배송·교환 등 다른 업무가 자동 기록한다. 원장이라 수동 등록·삭제 없음(CODING_GUIDE 2-9-1)
@RestController
@RequestMapping("/api/fact-inventory-transaction")
@RequiredArgsConstructor
public class FactInventoryTransactionController {

    private final InventoryTransactionDataService service;

    @GetMapping
    public Page<FactInventoryTransactionResponse> list(Pageable pageable) {
        return service.listInventoryTransactions(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactInventoryTransactionResponse> get(@PathVariable Long id) {
        return service.getInventoryTransaction(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
