package com.themountain.api.controller;

import com.themountain.api.dto.crm.FactCustomerPointResponse;
import com.themountain.api.service.CrmDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** FactCustomerPoint 조회 API. 조회 결과는 Response DTO로 반환한다. */
@RestController
@RequestMapping("/api/fact-customer-point")
@RequiredArgsConstructor
public class FactCustomerPointController {
    private final CrmDataService service;

    @GetMapping
    public Page<FactCustomerPointResponse> list(Pageable pageable) { return service.listCustomerPoints(pageable); }

    @GetMapping("/{id}")
    public ResponseEntity<FactCustomerPointResponse> get(@PathVariable Long id) {
        return service.getCustomerPoint(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
