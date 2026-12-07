package com.themountain.api.controller;

import com.themountain.api.auth.JwtAuthHelper;
import com.themountain.api.dto.crm.FactWishlistResponse;
import com.themountain.api.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
public class WishlistController {

    private final WishlistService wishlistService;
    private final JwtAuthHelper jwtAuthHelper;

    // 내 찜 목록
    @GetMapping
    public List<FactWishlistResponse> getWishlist(@RequestHeader("Authorization") String authHeader) {
        return wishlistService.getWishlist(jwtAuthHelper.requireCustomerId(authHeader));
    }

    // 찜 여부 확인 (비로그인은 찜 안 함으로 응답)
    @GetMapping("/{productId}")
    public Map<String, Boolean> isWished(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable String productId) {
        String customerId = jwtAuthHelper.extractCustomerId(authHeader);
        return Map.of("wished", customerId != null && wishlistService.isWished(customerId, productId));
    }

    // 찜 토글 (추가/해제)
    @PostMapping("/{productId}")
    public Map<String, Object> toggle(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable String productId) {
        boolean wished = wishlistService.toggle(jwtAuthHelper.requireCustomerId(authHeader), productId);
        return Map.of("wished", wished, "message", wished ? "찜했습니다." : "찜이 해제되었습니다.");
    }
}
