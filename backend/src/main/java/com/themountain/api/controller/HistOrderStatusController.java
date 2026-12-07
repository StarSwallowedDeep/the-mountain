package com.themountain.api.controller;

import com.themountain.api.dto.history.HistOrderStatusResponse;
import com.themountain.api.service.HistOrderStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// 주문 상태가 바뀔 때 자동 기록 — 수동 등록·삭제 없음(CODING_GUIDE 2-9-1)
/**
 * 도메인: N. 주문/결제/환불/반품/교환 (7단계 확장: 상태이력)
 * 테이블: hist_order_status
 */
@RestController
@RequestMapping("/api/hist-order-status")
@RequiredArgsConstructor
public class HistOrderStatusController {

    private final HistOrderStatusService service;

    @GetMapping
    public Page<HistOrderStatusResponse> list(Pageable pageable) {
        return service.list(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<HistOrderStatusResponse> get(@PathVariable Long id) {
        return service.get(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
