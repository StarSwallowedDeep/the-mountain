package com.themountain.api.controller;

import com.themountain.api.dto.hr.FactLaborCostActualResponse;
import com.themountain.api.service.HrDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** FactLaborCostActual 조회 API. 데이터는 LaborCostActualService가 자동 계산해 만든다. */
@RestController
@RequestMapping("/api/fact-labor-cost-actual")
@RequiredArgsConstructor
public class FactLaborCostActualController {
    private final HrDataService service;

    @GetMapping
    public Page<FactLaborCostActualResponse> list(Pageable pageable) {
        return service.listLaborCostActuals(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactLaborCostActualResponse> get(@PathVariable Long id) {
        return service.getLaborCostActual(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}