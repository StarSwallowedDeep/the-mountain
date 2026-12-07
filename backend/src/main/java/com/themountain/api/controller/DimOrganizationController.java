package com.themountain.api.controller;

import com.themountain.api.dto.hr.DimOrganizationResponse;
import com.themountain.api.service.HrDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** DimOrganization 조회 API. DB Entity를 직접 노출하지 않는다. */
@RestController
@RequestMapping("/api/dim-organization")
@RequiredArgsConstructor
public class DimOrganizationController {
    private final HrDataService service;

    @GetMapping
    public Page<DimOrganizationResponse> list(Pageable pageable) {
        return service.listOrganizations(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DimOrganizationResponse> get(@PathVariable Long id) {
        return service.getOrganization(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
