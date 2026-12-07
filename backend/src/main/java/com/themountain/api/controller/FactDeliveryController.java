package com.themountain.api.controller;

import com.themountain.api.dto.inventory.FactDeliveryResponse;
import com.themountain.api.service.InventoryTransactionDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fact-delivery")
@RequiredArgsConstructor
public class FactDeliveryController {
    private final InventoryTransactionDataService service;

    @GetMapping
    public Page<FactDeliveryResponse> list(Pageable pageable) {
        return service.listDeliveries(pageable);
    }
    @GetMapping("/{id}")
    public ResponseEntity<FactDeliveryResponse> get(@PathVariable String id) {
        return service.getDelivery(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    // 등록·삭제 API 없음: 주문 시 자동 생성되고 스케줄러가 상태를 바꾼다(CODING_GUIDE 2-9-1).
}
