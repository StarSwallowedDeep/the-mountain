package com.themountain.api.controller;

import com.themountain.api.dto.crm.DimCustomerRequest;
import com.themountain.api.dto.crm.DimCustomerResponse;
import com.themountain.api.service.CrmDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dim-customer")
@RequiredArgsConstructor
public class DimCustomerController {
    private final CrmDataService service;

    @GetMapping
    public Page<DimCustomerResponse> list(Pageable pageable) { return service.listCustomers(pageable); }

    @GetMapping("/{id}")
    public ResponseEntity<DimCustomerResponse> get(@PathVariable String id) {
        return service.getCustomer(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<DimCustomerResponse> update(@PathVariable String id, @Valid @RequestBody DimCustomerRequest request) {
        return service.updateCustomer(id, request).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
