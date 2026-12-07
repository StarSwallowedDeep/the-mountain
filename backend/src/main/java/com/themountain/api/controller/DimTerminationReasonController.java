package com.themountain.api.controller;

import com.themountain.api.dto.hr.DimTerminationReasonResponse;
import com.themountain.api.service.HrDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** DimTerminationReason 조회 API. DB Entity를 직접 노출하지 않는다. */
@RestController
@RequestMapping("/api/dim-termination-reason")
@RequiredArgsConstructor
public class DimTerminationReasonController {
    private final HrDataService service;

    @GetMapping
    public Page<DimTerminationReasonResponse> list(Pageable pageable) {
        return service.listTerminationReasons(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DimTerminationReasonResponse> get(@PathVariable String id) {
        return service.getTerminationReason(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
