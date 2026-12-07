package com.themountain.api.controller;


import com.themountain.api.dto.claim.AdminReturnResponse;
import com.themountain.api.dto.claim.ClaimInspectionRequest;
import com.themountain.api.service.ReturnService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@RestController
@RequestMapping("/api/admin/returns")
@RequiredArgsConstructor
public class AdminReturnController {

    private final ReturnService returnService;

    @GetMapping
    public Page<AdminReturnResponse> list(Pageable pageable) {
        return returnService.listReturns(pageable);
    }

    @PutMapping("/{returnId}/inspection")
    public ResponseEntity<?> completeInspection(@PathVariable Long returnId, @Valid @RequestBody ClaimInspectionRequest request) {
        return ResponseEntity.ok(returnService.completeInspection(returnId, request.getCondition()));
    }

}
