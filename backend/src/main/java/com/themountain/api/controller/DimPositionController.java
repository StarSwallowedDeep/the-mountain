package com.themountain.api.controller;

import com.themountain.api.dto.hr.DimPositionResponse;
import com.themountain.api.service.HrDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** DimPosition 조회 API. DB Entity를 직접 노출하지 않는다. */
@RestController
@RequestMapping("/api/dim-position")
@RequiredArgsConstructor
public class DimPositionController {
    private final HrDataService service;

    @GetMapping
    public Page<DimPositionResponse> list(Pageable pageable) {
        return service.listPositions(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DimPositionResponse> get(@PathVariable Long id) {
        return service.getPosition(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
