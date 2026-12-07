package com.themountain.api.controller;

import com.themountain.api.dto.crm.HistCustomerGradeResponse;
import com.themountain.api.service.CrmDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** HistCustomerGrade 조회 API. 조회 결과는 Response DTO로 반환한다. */
@RestController
@RequestMapping("/api/hist-customer-grade")
@RequiredArgsConstructor
public class HistCustomerGradeController {
    private final CrmDataService service;

    @GetMapping
    public Page<HistCustomerGradeResponse> list(Pageable pageable) { return service.listCustomerGrades(pageable); }

    @GetMapping("/{id}")
    public ResponseEntity<HistCustomerGradeResponse> get(@PathVariable Long id) {
        return service.getCustomerGrade(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
