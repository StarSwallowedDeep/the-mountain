package com.themountain.api.controller;

import com.themountain.api.auth.JwtAuthHelper;
import com.themountain.api.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;
    private final JwtAuthHelper jwtAuthHelper;

    @GetMapping("/my")
    public ResponseEntity<List<Map<String, Object>>> getMyCoupons(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        String customerId = jwtAuthHelper.extractCustomerId(authHeader);
        if (customerId == null) return ResponseEntity.ok(List.of());
        return ResponseEntity.ok(couponService.getAvailableCoupons(customerId));
    }
}
