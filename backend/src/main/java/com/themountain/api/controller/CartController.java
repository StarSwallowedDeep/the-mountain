package com.themountain.api.controller;

import com.themountain.api.dto.cart.CartAddRequest;
import com.themountain.api.dto.cart.CartItemResponse;
import com.themountain.api.dto.cart.CartMergeRequest;
import com.themountain.api.dto.cart.CartQtyRequest;
import com.themountain.api.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ResponseEntity<List<CartItemResponse>> getCart(
            @RequestParam(required = false) String customerId,
            @RequestParam(required = false) String guestId) {
        return ResponseEntity.ok(cartService.getCartItems(customerId, guestId));
    }

    @PostMapping
    public ResponseEntity<CartItemResponse> addToCart(@Valid @RequestBody CartAddRequest req) {
        return ResponseEntity.ok(cartService.addItem(req));
    }

    @PutMapping("/{cartId}")
    public ResponseEntity<CartItemResponse> updateQty(
            @PathVariable Long cartId,
            @Valid @RequestBody CartQtyRequest req) {
        return ResponseEntity.ok(cartService.updateQty(cartId, req.getQty()));
    }

    @DeleteMapping("/{cartId}")
    public ResponseEntity<Void> removeItem(@PathVariable Long cartId) {
        cartService.removeItem(cartId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/merge")
    public ResponseEntity<Void> mergeCart(@Valid @RequestBody CartMergeRequest req) {
        cartService.mergeGuestCart(req);
        return ResponseEntity.ok().build();
    }
}
