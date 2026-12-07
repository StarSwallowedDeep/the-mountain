package com.themountain.api.controller;

import com.themountain.api.dto.hr.DimJobResponse;
import com.themountain.api.service.HrDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** DimJob 조회 API. DB Entity를 직접 노출하지 않는다. */
@RestController
@RequestMapping("/api/dim-job")
@RequiredArgsConstructor
public class DimJobController {
    private final HrDataService service;

    @GetMapping
    public Page<DimJobResponse> list(Pageable pageable) {
        return service.listJobs(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DimJobResponse> get(@PathVariable Long id) {
        return service.getJob(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
