package com.themountain.api.controller;

import com.themountain.api.dto.inventory.FactDeliveryTrackingResponse;
import com.themountain.api.service.InventoryTransactionDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fact-delivery-tracking")
@RequiredArgsConstructor
public class FactDeliveryTrackingController {
    private final InventoryTransactionDataService service;

    @GetMapping
    public Page<FactDeliveryTrackingResponse> list(Pageable pageable) {
        return service.listDeliveryTracking(pageable);
    }
    @GetMapping("/{id}")
    public ResponseEntity<FactDeliveryTrackingResponse> get(@PathVariable Long id) {
        return service.getDeliveryTracking(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    // 등록·삭제 API 없음: 스케줄러가 배송 시작·완료 때 자동 기록한다.
}
