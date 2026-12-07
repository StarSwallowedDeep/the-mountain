package com.themountain.api.controller;

import com.themountain.api.dto.crm.FactCouponUsageResponse;
import com.themountain.api.service.CrmDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** FactCouponUsage 조회 API. 조회 결과는 Response DTO로 반환한다. */
@RestController
@RequestMapping("/api/fact-coupon-usage")
@RequiredArgsConstructor
public class FactCouponUsageController {
    private final CrmDataService service;

    @GetMapping
    public Page<FactCouponUsageResponse> list(Pageable pageable) { return service.listCouponUsage(pageable); }

    @GetMapping("/{id}")
    public ResponseEntity<FactCouponUsageResponse> get(@PathVariable Long id) {
        return service.getCouponUsage(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
