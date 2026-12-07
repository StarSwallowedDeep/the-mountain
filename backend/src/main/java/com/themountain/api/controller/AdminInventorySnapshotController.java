package com.themountain.api.controller;

import com.themountain.api.dto.inventory.SnapInventoryGenerateResponse;
import com.themountain.api.service.InventorySnapshotService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/inventory/snapshot")
@RequiredArgsConstructor
public class AdminInventorySnapshotController {

    private final InventorySnapshotService snapshotService;

    // 기준일의 재고 스냅샷을 다시 만든다 (같은 날짜의 기존 행은 교체)
    @PostMapping("/generate")
    public ResponseEntity<SnapInventoryGenerateResponse> generate(@RequestParam String snapshotDate) {
        return ResponseEntity.ok(snapshotService.generate(snapshotDate));
    }
}