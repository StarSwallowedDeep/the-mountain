package com.themountain.api.controller;

import com.themountain.api.dto.hr.DimEmployeeResponse;
import com.themountain.api.service.HrDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** DimEmployee 조회 API. DB Entity를 직접 노출하지 않는다. */
@RestController
@RequestMapping("/api/dim-employee")
@RequiredArgsConstructor
public class DimEmployeeController {
    private final HrDataService service;

    @GetMapping
    public Page<DimEmployeeResponse> list(Pageable pageable) {
        return service.listEmployees(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DimEmployeeResponse> get(@PathVariable String id) {
        return service.getEmployee(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
