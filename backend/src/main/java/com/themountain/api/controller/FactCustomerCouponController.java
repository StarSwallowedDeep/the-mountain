package com.themountain.api.controller;

import com.themountain.api.dto.crm.FactCustomerCouponListResponse;
import com.themountain.api.dto.crm.FactCustomerCouponResponse;
import com.themountain.api.service.CrmDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fact-customer-coupon")
@RequiredArgsConstructor
public class FactCustomerCouponController {
    private final CrmDataService service;

    @GetMapping
    public Page<FactCustomerCouponListResponse> list(Pageable pageable) { return service.listCustomerCoupons(pageable); }

    @GetMapping("/{id}")
    public ResponseEntity<FactCustomerCouponResponse> get(@PathVariable Long id) {
        return service.getCustomerCoupon(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!service.deleteCustomerCoupon(id)) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }
}
