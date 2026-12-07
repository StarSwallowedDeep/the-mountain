package com.themountain.api.controller;

import com.themountain.api.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/inventory")
@RequiredArgsConstructor
public class AdminInventoryController {

    private final InventoryService inventoryService;

    /** 상품(SKU)별 판매 가능 재고 {productId: qty}. 원장 기록이 없는 상품은 포함되지 않는다(재고 0). */
    @GetMapping("/stock")
    public ResponseEntity<Map<String, Long>> stock() {
        return ResponseEntity.ok(inventoryService.getSellableQtyMap());
    }
}
