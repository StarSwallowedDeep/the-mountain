package com.themountain.api.controller;


import com.themountain.api.auth.JwtAuthHelper;
import com.themountain.api.dto.order.OrderSummaryResponse;
import com.themountain.api.dto.order.PlaceOrderRequest;
import com.themountain.api.dto.order.PlaceOrderResponse;
import com.themountain.api.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final JwtAuthHelper jwtAuthHelper;

    @PostMapping
    public ResponseEntity<?> placeOrder(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @Valid @RequestBody PlaceOrderRequest req) {
        String customerId = jwtAuthHelper.extractCustomerId(authHeader);
        PlaceOrderResponse response = orderService.placeOrder(customerId, req);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<?> getOrders(@RequestParam String customerId) {
        List<OrderSummaryResponse> orders = orderService.getOrders(customerId);
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/guest")
    public ResponseEntity<?> getGuestOrder(
            @RequestParam String orderId,
            @RequestParam String email) {
        return ResponseEntity.ok(orderService.getGuestOrder(orderId, email));
    }

    @PostMapping("/{orderId}/confirm")
    public ResponseEntity<?> confirmPurchase(
            @PathVariable String orderId,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        String customerId = jwtAuthHelper.extractCustomerId(authHeader);
        orderService.confirmPurchase(orderId, customerId);
        return ResponseEntity.ok(Map.of("message", "구매확정이 완료되었습니다."));
    }
}
