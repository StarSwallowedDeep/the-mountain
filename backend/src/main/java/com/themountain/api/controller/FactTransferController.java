package com.themountain.api.controller;

import com.themountain.api.dto.inventory.FactTransferRequest;
import com.themountain.api.dto.inventory.FactTransferResponse;
import com.themountain.api.service.InventoryTransactionDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fact-transfer")
@RequiredArgsConstructor
public class FactTransferController {
    private final InventoryTransactionDataService service;

    @GetMapping
    public Page<FactTransferResponse> list(Pageable pageable) {
        return service.listTransfers(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactTransferResponse> get(@PathVariable Long id) {
        return service.getTransfer(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactTransferResponse create(@Valid @RequestBody FactTransferRequest request) {
        return service.createTransfer(request);
    }

    // 삭제 대신 취소로 정정한다(이동 행은 남기고 원장에 반대 부호 행을 추가).
    @PostMapping("/{id}/cancel")
    public FactTransferResponse cancel(@PathVariable Long id) {
        return service.cancelTransfer(id);
    }
}
