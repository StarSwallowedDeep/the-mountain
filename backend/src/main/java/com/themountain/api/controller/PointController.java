package com.themountain.api.controller;

import com.themountain.api.auth.JwtAuthHelper;
import com.themountain.api.service.PointService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/points")
@RequiredArgsConstructor
public class PointController {

    private final PointService pointService;
    private final JwtAuthHelper jwtAuthHelper;

    @GetMapping("/balance")
    public ResponseEntity<?> getBalance(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        String customerId = jwtAuthHelper.extractCustomerId(authHeader);
        if (customerId == null) {
            return ResponseEntity.ok(Map.of("balance", 0));
        }
        return ResponseEntity.ok(Map.of("balance", pointService.getBalance(customerId)));
    }
}
