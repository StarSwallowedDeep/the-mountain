package com.themountain.api.controller;

import com.themountain.api.dto.masterdata.DimCouponRequest;
import com.themountain.api.dto.masterdata.DimCouponResponse;
import com.themountain.api.service.EventMasterDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dim-coupon")
@RequiredArgsConstructor
public class DimCouponController {
    private final EventMasterDataService service;

    @GetMapping
    public Page<DimCouponResponse> list(Pageable pageable) {
        return service.listCoupons(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DimCouponResponse> get(@PathVariable Long id) {
        return service.getCoupon(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public DimCouponResponse create(@Valid @RequestBody DimCouponRequest request) {
        return service.createCoupon(request);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DimCouponResponse> update(@PathVariable Long id, @Valid @RequestBody DimCouponRequest request) {
        return service.updateCoupon(id, request).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.deleteCoupon(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
