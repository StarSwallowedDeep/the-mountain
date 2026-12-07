package com.themountain.api.controller;


import com.themountain.api.dto.claim.ClaimRequest;
import com.themountain.api.dto.claim.ClaimResponse;
import com.themountain.api.service.ClaimService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class ClaimController {

    private final ClaimService claimService;

    @PostMapping("/{orderId}/claims")
    public ResponseEntity<?> processClaim(
            @PathVariable String orderId,
            @Valid @RequestBody ClaimRequest req) {
        ClaimResponse response = claimService.processClaim(orderId, req);
        return ResponseEntity.ok(response);
    }
}
