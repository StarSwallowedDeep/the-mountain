package com.themountain.api.controller;

import com.themountain.api.dto.crm.FactCustomerActivityResponse;
import com.themountain.api.service.CrmDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** FactCustomerActivity 조회 API. 조회 결과는 Response DTO로 반환한다. */
@RestController
@RequestMapping("/api/fact-customer-activity")
@RequiredArgsConstructor
public class FactCustomerActivityController {
    private final CrmDataService service;

    @GetMapping
    public Page<FactCustomerActivityResponse> list(Pageable pageable) { return service.listCustomerActivities(pageable); }

    @GetMapping("/{id}")
    public ResponseEntity<FactCustomerActivityResponse> get(@PathVariable Long id) {
        return service.getCustomerActivity(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
