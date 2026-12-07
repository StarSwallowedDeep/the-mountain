package com.themountain.api.controller;

import com.themountain.api.dto.crm.FactCsInquiryResponse;
import com.themountain.api.service.CsInquiryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fact-cs-inquiry")
@RequiredArgsConstructor
public class FactCsInquiryController {
    private final CsInquiryService service;
    @GetMapping public Page<FactCsInquiryResponse> list(Pageable pageable) { return service.listAllInquiries(pageable); }
    @GetMapping("/{id}") public ResponseEntity<FactCsInquiryResponse> get(@PathVariable Long id) {
        return service.getInquiry(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
