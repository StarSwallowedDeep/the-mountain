package com.themountain.api.controller;


import com.themountain.api.auth.JwtAuthHelper;
import com.themountain.api.dto.inquiry.InquiryRequest;
import com.themountain.api.dto.inquiry.InquiryResponse;
import com.themountain.api.service.CsInquiryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inquiries")
@RequiredArgsConstructor
public class CsInquiryController {

    private final CsInquiryService inquiryService;
    private final JwtAuthHelper jwtAuthHelper;

    @GetMapping
    public List<InquiryResponse> getMyInquiries(@RequestHeader("Authorization") String authHeader) {
        return inquiryService.getMyInquiries(jwtAuthHelper.requireCustomerId(authHeader));
    }

    @PostMapping
    public InquiryResponse createInquiry(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody InquiryRequest req) {
        return inquiryService.createInquiry(jwtAuthHelper.requireCustomerId(authHeader), req);
    }

    @DeleteMapping("/{inquiryId}")
    public ResponseEntity<Void> deleteInquiry(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long inquiryId) {
        inquiryService.deleteInquiry(jwtAuthHelper.requireCustomerId(authHeader), inquiryId);
        return ResponseEntity.noContent().build();
    }
}
