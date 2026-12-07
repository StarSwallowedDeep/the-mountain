package com.themountain.api.controller;

import com.themountain.api.dto.inventory.SnapInventoryResponse;
import com.themountain.api.service.InventoryTransactionDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** 재고 스냅샷 조회 API. 데이터는 InventorySnapshotService 가 월말 기준으로 자동 생성한다(수동 등록·삭제 없음). */
@RestController
@RequestMapping("/api/snap-inventory")
@RequiredArgsConstructor
public class SnapInventoryController {
    private final InventoryTransactionDataService service;

    @GetMapping
    public Page<SnapInventoryResponse> list(Pageable pageable) {
        return service.listSnapshots(pageable);
    }
    @GetMapping("/{id}")
    public ResponseEntity<SnapInventoryResponse> get(@PathVariable Long id) {
        return service.getSnapshot(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
